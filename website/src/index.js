/**
 * MyManager website Worker.
 *
 * For now this only hosts the privacy policy (the app links to it) and
 * redirects the main screen `/` there. When the real website is built, its
 * pages/assets go in `public/` and this redirect can be removed.
 */
export default {
  async fetch(request, env) {
    const url = new URL(request.url);

    if (url.pathname === "/") {
      return Response.redirect(new URL("/privacy-policy.html", url), 302);
    }

    if (env.ASSETS) {
      return env.ASSETS.fetch(request);
    }

    return new Response("Not found", { status: 404 });
  },
};
