# Movebox metadata provider (server)

Metadata-only Stremio add-on for `https://movebox.run`. It reads public Movebox HTML pages and returns catalogs and details. It never returns stream URLs, downloads or DRM data.

The Dekho Box app calls this service from `MoveboxMetadataProvider` and from the recommended add-on card.

## Layout

| Path | Purpose |
| --- | --- |
| `index.js` | Vercel entrypoint. Exports the Express app as a default export. |
| `server/app.js` | The Express app: routes, parsing, cache. |
| `server/dev.js` | Local listener (`npm start`). Not used by Vercel. |
| `vercel.json` | Function size and CORS headers. No rewrites needed. |
| `package.json` | `type: module`, Express and Cheerio. |

## Why the earlier deployment returned HTTP 500

Vercel looks for an Express app in `app.js`, `index.js` or `server.js` at the project root, or in `src/`, and it needs a **default export** of the app. The first deployment only had `server/index.js`, which called `app.listen()` and exported nothing. The build finished ("Using index.js as the root entrypoint"), but the function had no handler, so every request failed with `FUNCTION_INVOCATION_FAILED`.

The fix is the root `index.js`, which exports the app:

```js
import app from "./server/app.js";
export default app;
```

## Run locally

```bash
cd movebox-server
npm install
npm start          # http://localhost:7000
```

Optional environment variables: `PORT`, `HOST`, `MOVEBOX_BASE_URL`, `CACHE_TTL_MS`. See `.env.example`.

## Endpoints

```text
GET /                                              service info
GET /health                                        health check
GET /manifest.json                                 Stremio manifest
GET /catalog/movie/movebox_movies.json             movies   (50 per page)
GET /catalog/series/movebox_series.json            series   (50 per page)
GET /catalog/series/movebox_anime.json             anime    (50 per page)
GET /catalog/<type>/<id>/search=<q>.json           search: path form (Stremio)
GET /catalog/<type>/<id>.json?search=<q>           search: query form
GET /catalog/<type>/<id>/skip=<n>.json             paging
GET /meta/movie/movebox:<slug>.json                movie details
GET /meta/series/movebox:<slug>.json               series details
```

## Deploy

1. In Vercel, open the project `movebox-metadata-provider`.
2. Settings → General → **Root Directory** = `movebox-server`. Framework preset: **Express**.
3. Deploy one of these ways:
   - From git: push this folder, then redeploy the project.
   - From the CLI: `cd movebox-server && npx vercel --prod`.
4. Check `https://movebox-metadata-provider.vercel.app/health`. It must return `{"ok":true,...}`.

No environment variables are required. The app uses `https://movebox.run` by default.

## Known limits

- Catalog posters are `null`. The site draws card covers in the browser, so the HTML has no image URL; detail pages still return a poster.
- Catalog items are the sections of the public home page, not a site-wide search index. Search filters those items.
- The parser depends on the site's HTML structure. A site redesign can empty the catalogs.
- Respect Movebox's terms, robots rules and rate limits.
