const { onDocumentDeleted } = require("firebase-functions/v2/firestore");
const admin = require("firebase-admin");
const cloudinary = require("cloudinary").v2;

admin.initializeApp();

cloudinary.config({
  cloud_name: process.env.CLOUDINARY_NAME || "",
  api_key: process.env.CLOUDINARY_KEY || "",
  api_secret: process.env.CLOUDINARY_SECRET || "",
});

exports.onProductDeleted = onDocumentDeleted(
  "users/{uid}/products/{productId}",
  async (event) => {
    const snap = event.data;
    if (!snap) return;

    const data = snap.data();
    const publicIds = data.cloudinaryPublicIds || [];

    if (publicIds.length === 0) {
      console.log(`No Cloudinary images to delete for product ${event.params.productId}`);
      return;
    }

    console.log(
      `Deleting ${publicIds.length} Cloudinary image(s) for product ${event.params.productId}`
    );

    const deletePromises = publicIds.map((publicId) =>
      cloudinary.uploader
        .destroy(publicId)
        .then((result) => console.log(`Deleted ${publicId}: ${result.result}`))
        .catch((err) => console.error(`Failed to delete ${publicId}:`, err))
    );

    await Promise.all(deletePromises);
    console.log(`Finished cleaning up images for product ${event.params.productId}`);
  }
);

// Cloudinary destroy requests must be signed with the API secret, which never
// ships in the Android app. Sweep every asset the user uploaded when their
// account document is deleted. Product images are normally cleaned up by
// onProductDeleted, but that cleanup can fail or be skipped, and a logo may be
// left behind even when no product exists, so the prefix delete is the backstop.
exports.onUserDeleted = onDocumentDeleted(
  { document: "users/{uid}", retry: true },
  async (event) => {
    const uid = event.params.uid;
    const prefix = `users/${uid}/`;

    if (
      !process.env.CLOUDINARY_NAME ||
      !process.env.CLOUDINARY_KEY ||
      !process.env.CLOUDINARY_SECRET
    ) {
      console.error(`Cloudinary is not configured; cannot delete images for user ${uid}`);
      return;
    }

    try {
      let deletedCount = 0;
      let nextCursor;

      // Cloudinary deletes at most 1000 assets per call and returns a cursor
      // when more remain. Keep going so large catalogs are fully removed.
      do {
        const result = await cloudinary.api.delete_resources_by_prefix(
          prefix,
          null,
          nextCursor ? { next_cursor: nextCursor } : {}
        );
        deletedCount += Object.keys(result.deleted || {}).length;
        nextCursor = result.partial ? result.next_cursor : undefined;
      } while (nextCursor);

      console.log(`Deleted ${deletedCount} Cloudinary resource(s) for user ${uid}`);
    } catch (err) {
      // Throw so the function is retried — deleting an already-missing asset is harmless.
      console.error(`Failed to delete Cloudinary resources for user ${uid}:`, err);
      throw err;
    }
  }
);
