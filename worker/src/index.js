import { createRemoteJWKSet, jwtVerify } from "jose";

/**
 * Signed Cloudinary cleanup endpoint.
 *
 * The Android app sends the signed-in user's Firebase ID token. We verify it
 * against Google's public keys, derive the UID from the token, and only ever
 * touch assets under that user's own `users/<uid>/` prefix. Cloudinary API
 * credentials live in Worker secrets and never ship in the APK.
 */

const FIREBASE_JWKS = createRemoteJWKSet(
  new URL(
    "https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com"
  )
);

const LIST_PAGE_SIZE = 500;
// Cloudinary accepts at most 100 public IDs per delete call.
const DELETE_BATCH_SIZE = 100;

export default {
  async fetch(request, env) {
    try {
      const url = new URL(request.url);

      if (request.method === "GET" && url.pathname === "/health") {
        return json({ ok: true });
      }

      if (request.method !== "POST") {
        return json({ error: "Method not allowed" }, 405);
      }

      if (
        url.pathname !== "/delete-user-assets" &&
        url.pathname !== "/delete-assets"
      ) {
        return json({ error: "Not found" }, 404);
      }

      const configError = validateConfig(env);
      if (configError) {
        console.error(configError);
        return json({ error: "Server is not configured" }, 500);
      }

      let uid;
      try {
        uid = await verifyFirebaseToken(request, env);
      } catch (err) {
        console.warn("Rejected request with invalid Firebase token:", err.message);
        return json({ error: "Unauthorized" }, 401);
      }

      if (url.pathname === "/delete-user-assets") {
        const prefix = `users/${uid}/`;
        const publicIds = await listPublicIds(env, prefix);
        const deleted = await deletePublicIds(env, publicIds);
        console.log(`Deleted ${deleted} Cloudinary resource(s) for user ${uid}`);
        return json({ deleted });
      }

      const body = await readJson(request);
      const requested = Array.isArray(body.publicIds) ? body.publicIds : null;
      if (!requested) {
        return json({ error: "publicIds must be an array" }, 400);
      }

      const prefix = `users/${uid}/`;
      const invalid = requested.filter(
        (id) => typeof id !== "string" || !id.startsWith(prefix)
      );
      if (invalid.length > 0) {
        return json({ error: "publicIds contain assets outside your account" }, 403);
      }

      const deleted = await deletePublicIds(env, [...new Set(requested)]);
      console.log(`Deleted ${deleted} Cloudinary resource(s) for user ${uid}`);
      return json({ deleted });
    } catch (err) {
      console.error("Cleanup request failed:", err);
      if (err instanceof HttpError) {
        return json({ error: err.message }, err.status);
      }
      return json({ error: "Cleanup failed" }, 500);
    }
  },
};

function validateConfig(env) {
  if (!env.CLOUDINARY_CLOUD_NAME) return "CLOUDINARY_CLOUD_NAME is not set";
  if (!env.CLOUDINARY_API_KEY) return "CLOUDINARY_API_KEY is not set";
  if (!env.CLOUDINARY_API_SECRET) return "CLOUDINARY_API_SECRET is not set";
  if (!env.FIREBASE_PROJECT_ID) return "FIREBASE_PROJECT_ID is not set";
  return null;
}

async function verifyFirebaseToken(request, env) {
  const header = request.headers.get("Authorization") || "";
  const match = header.match(/^Bearer\s+(.+)$/i);
  if (!match) throw new Error("Missing bearer token");

  const projectId = env.FIREBASE_PROJECT_ID;
  const { payload } = await jwtVerify(match[1], FIREBASE_JWKS, {
    issuer: `https://securetoken.google.com/${projectId}`,
    audience: projectId,
    algorithms: ["RS256"],
  });

  if (!payload.sub) throw new Error("Token has no subject");
  return payload.sub;
}

async function listPublicIds(env, prefix) {
  const ids = [];
  let cursor = null;

  do {
    const url = cloudinaryUrl(env, "resources/image/upload");
    url.searchParams.set("prefix", prefix);
    url.searchParams.set("max_results", String(LIST_PAGE_SIZE));
    if (cursor) url.searchParams.set("next_cursor", cursor);

    const res = await fetch(url, {
      headers: { Authorization: cloudinaryAuth(env) },
    });
    if (!res.ok) {
      throw new Error(`Cloudinary list failed (${res.status}): ${await res.text()}`);
    }

    const data = await res.json();
    for (const resource of data.resources || []) {
      if (resource.public_id) ids.push(resource.public_id);
    }
    cursor = data.next_cursor || null;
  } while (cursor);

  return ids;
}

async function deletePublicIds(env, publicIds) {
  let deleted = 0;

  for (let i = 0; i < publicIds.length; i += DELETE_BATCH_SIZE) {
    const batch = publicIds.slice(i, i + DELETE_BATCH_SIZE);
    const url = cloudinaryUrl(env, "resources/image/upload");
    const form = new URLSearchParams();
    for (const id of batch) form.append("public_ids[]", id);

    const res = await fetch(url, {
      method: "DELETE",
      headers: {
        Authorization: cloudinaryAuth(env),
        "Content-Type": "application/x-www-form-urlencoded",
      },
      body: form.toString(),
    });
    if (!res.ok) {
      throw new Error(`Cloudinary delete failed (${res.status}): ${await res.text()}`);
    }

    const data = await res.json();
    deleted += Object.keys(data.deleted || {}).length;
  }

  return deleted;
}

function cloudinaryUrl(env, path) {
  return new URL(
    `https://api.cloudinary.com/v1_1/${env.CLOUDINARY_CLOUD_NAME}/${path}`
  );
}

function cloudinaryAuth(env) {
  const token = btoa(`${env.CLOUDINARY_API_KEY}:${env.CLOUDINARY_API_SECRET}`);
  return `Basic ${token}`;
}

async function readJson(request) {
  try {
    return await request.json();
  } catch {
    throw new HttpError("Request body must be valid JSON", 400);
  }
}

function json(body, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: { "content-type": "application/json; charset=utf-8" },
  });
}

class HttpError extends Error {
  constructor(message, status) {
    super(message);
    this.status = status;
  }
}
