# MyManager website

Cloudflare Worker (`mymanager`) that will host the MyManager website.

- Live URL: https://mymanager.2corestudio.workers.dev
- For now it serves only the privacy policy at `/privacy-policy.html`
  (the app's Help & Support → Privacy Policy links there), and `/`
  redirects to it. The full website will be added under `public/` later.
- The Cloudinary cleanup API is a separate Worker in `../worker/`
  (`mymanager-cleanup`); this Worker has no secrets.

## Deploy

From this directory:

```powershell
npx wrangler deploy
```

Edit `public/privacy-policy.html` for policy content changes, redeploy,
then verify the live page.
