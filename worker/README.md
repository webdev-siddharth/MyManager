# MyManager Cloudinary cleanup Worker

Cloudflare Worker that deletes Cloudinary assets with the API secret kept
server-side. The Android app sends its Firebase ID token; the Worker verifies it
against Google's public keys and derives the UID, so a caller can only delete
assets under `users/<their-uid>/`.

## Endpoints

- `POST /delete-user-assets` — lists and deletes every asset under the caller's
  `users/<uid>/` prefix (paginated, up to 500 assets per list page).
- `POST /delete-assets` — body `{ "publicIds": ["users/<uid>/..."] }`; deletes
  the given assets after checking each one belongs to the caller.
- `GET /health` — liveness check.

All cleanup endpoints require `Authorization: Bearer <Firebase ID token>`.

## Deploy

From this directory:

```powershell
npx wrangler login
npx wrangler secret put CLOUDINARY_CLOUD_NAME
npx wrangler secret put CLOUDINARY_API_KEY
npx wrangler secret put CLOUDINARY_API_SECRET
npx wrangler deploy
```

Enter each value at the prompt. The Cloudinary API key/secret are under
Cloudinary Console → Settings → API Keys. Do not put them in `wrangler.toml`.

`FIREBASE_PROJECT_ID` is set in `wrangler.toml` (`core-2-studio`).

Wrangler prints the deployed URL, for example:

```text
https://mymanager-cleanup.<subdomain>.workers.dev
```

Add it to the repo's `local.properties`:

```properties
CLEANUP_WORKER_URL=https://mymanager-cleanup.<subdomain>.workers.dev
```

Then rebuild the app. Release builds fail if this property is missing.

## Verify

```powershell
npx wrangler tail
```

Delete a throwaway account in the app. The log should show
`Deleted N Cloudinary resource(s) for user <uid>`. Check that Cloudinary no
longer has assets under `users/<uid>/`.

## Notes

- Existing users and images are untouched until that user deletes an account
  or product in a build that calls this Worker.
- If the Worker is unavailable, account deletion continues and reports an
  image-cleanup warning; the remaining assets stay under the user's prefix.
- `functions/` contains an equivalent Firebase implementation that is not
  deployed. Do not deploy both unless you want duplicate cleanup.
