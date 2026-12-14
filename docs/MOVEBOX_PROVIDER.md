# Movebox metadata provider

Metadata-only integration of the Movebox metadata service. No stream, download or DRM code is part of it.

## What is wired in

| Part | File |
| --- | --- |
| Native provider (`UniversalPlugin`, metadata only) | `core/src/main/java/com/akhil/dekhobox/core/providers/movebox/MoveboxMetadataProvider.kt` |
| Provider registration at app start | `app/src/main/java/com/akhil/dekhobox/DekhoBoxApp.kt` |
| Detail routing for native metadata providers | `core/src/main/java/com/akhil/dekhobox/core/repository/ProviderRepository.kt` (`providesMetadataDetails`) |
| Stremio addon URL constant | `core/src/main/java/com/akhil/dekhobox/core/addons/AddonRepository.kt` (`MOVEBOX_MANIFEST_URL`) |
| Recommended addon card (one-tap install) | `app/src/main/java/com/akhil/dekhobox/ui/settings/pages/PluginsSettingsPage.kt` |
| Unit tests | `core/src/test/java/com/akhil/dekhobox/core/providers/movebox/MoveboxMetadataProviderTest.kt` |

Service base URL: `https://movebox-metadata-provider.vercel.app`
Stremio manifest: `https://movebox-metadata-provider.vercel.app/manifest.json`

## Behaviour

- `getHomeCatalog()` reads the three catalogs: `movebox_movies`, `movebox_series`, `movebox_anime`.
- `search()` asks the three catalogs in parallel with the `?search=` filter and removes duplicate ids.
- `getDetails()` reads `/meta/{movie|series}/<id>.json` and maps title, synopsis, genres, poster, backdrop, year and rating. It also strips the site's `Watch ... Streaming Online on Movebox` title wrapper.
- `getStreamLinks()` always returns an empty result. Playback for Movebox items is intentionally absent.
- Responses are cached in memory for 5 minutes. Network errors, timeouts and non-2xx answers return empty data and never throw.
- The provider reports `providesMetadataDetails = true`, so `ProviderRepository.getDetails` asks it before the generic custom-id fallback that would otherwise return a live-channel stub.

## Endpoint test results

Tested on 13 December 2026.

Deployed service (all paths): **failing**. Every request returns HTTP 500 with `x-vercel-error: FUNCTION_INVOCATION_FAILED`. The cause is the missing root entrypoint: Vercel needs a root `app.js`/`index.js` that default-exports the Express app, and the first deployment only had `server/index.js` with an `app.listen()` call and no export.

```text
/manifest.json
/health
/catalog/movie/movebox_movies.json
/meta/movie/movebox:<id>.json
```

The Vercel project `movebox-metadata-provider` shows the production deployment as READY, so the failure is at runtime, not at build time. Its previous deployment failed to build with `No entrypoint found in "/vercel/build"`.

The corrected package in `movebox-server/`, run locally with `npm install && npm start` (14 December 2026):

```text
GET /health                                          200  metadata-only ok
GET /manifest.json                                   200  3 catalogs, resources catalog + meta
GET /catalog/movie/movebox_movies.json               200  50 items, about 1.0 s cold
GET /catalog/series/movebox_series.json              200  50 items
GET /catalog/series/movebox_anime.json               200  26 items
GET /catalog/series/movebox_series/search=percy.json 200  1 item (path form)
GET /catalog/series/movebox_anime.json?search=dragon 200  1 item (query form)
GET /catalog/movie/movebox_movies/skip=100.json      200  next page
GET /catalog/tv/movebox_movies.json                  400  empty metas
GET /catalog/movie/nope.json                         404  empty metas
GET /meta/movie/movebox:jagun-jagun-2-war-of-warriors-uZlUXjCLZz7.json  200  title, poster, year, genres, synopsis
GET /meta/series/movebox:percy-jackson-and-the-olympians-OxG19N1Uao3.json  200  type series, title cleaned
GET /meta/movie/bad-id.json                          400  empty meta
```

## Server package

The deployable service lives in `movebox-server/`. It is a metadata-only Express app with a root `index.js` entrypoint for Vercel. See `movebox-server/README.md` for the layout, the deploy steps and the local test results.

## Known limits

- The deployed service at `https://movebox-metadata-provider.vercel.app` still returns HTTP 500 until `movebox-server/` is deployed as the project root.
- The service parses the public Movebox home page. Section headings now drive the type, so movies, series and anime each return items locally (50, 50 and 26).
- Catalog posters are `null` because the site draws card covers in the browser; detail pages do return the poster.
- Search works in both forms: `?search=` and Stremio's path form `/catalog/<type>/<id>/search=<q>.json`.
- Catalog items are a snapshot of the public home page, not a full site search.
