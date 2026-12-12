# Cloud Functions (alternative)

> **Not currently deployed.** The app uses the Cloudflare Worker in `worker/`
> instead, because Firebase Cloud Functions require the Blaze plan. This
> directory is kept as an alternative implementation; do not deploy both.

Firebase Cloud Functions for MyManager.

## Setup

```bash
npm install
```

## Configuration

The functions read Cloudinary credentials from environment variables:

- `CLOUDINARY_NAME` — Cloudinary cloud name
- `CLOUDINARY_KEY` — Cloudinary API key
- `CLOUDINARY_SECRET` — Cloudinary API secret

Set them in `functions/.env` (gitignored) or as environment variables on the
deployed functions before deploying. The API secret must stay server-side;
Cloudinary destroy requests are signed inside these functions and the secret
is never shipped in the Android app.

## Deploy

```bash
firebase deploy
```

## Functions

- `onProductDeleted` — Cleans up Cloudinary images when a product is deleted from Firestore
- `onUserDeleted` — Deletes all Cloudinary images under `users/{uid}/` (product photos and business logo) when a user account is deleted from Firestore
