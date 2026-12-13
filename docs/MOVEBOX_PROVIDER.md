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

Deployed service (all paths): **failing**. Every request returns HTTP 500 with `x-vercel-error: FUNCTION_INVOCATION_FAILED`.

```text
/manifest.json
/health
/catalog/movie/movebox_movies.json
/meta/movie/movebox:<id>.json
```

The Vercel project `movebox-metadata-provider` shows the production deployment as READY, so the failure is at runtime, not at build time. Its previous deployment failed to build with `No entrypoint found in "/vercel/build"`.

Same server source, run locally with `npm install && node server/index.js`:

```text
GET /health                                200  metadata-only ok
GET /manifest.json                         200  3 catalogs, resources catalog + meta
GET /catalog/movie/movebox_movies.json     200  50 items
GET /catalog/series/movebox_series.json    200  0 items
GET /catalog/series/movebox_anime.json     200  0 items
GET /catalog/movie/movebox_movies.json?search=raj   200  filtered items
GET /meta/movie/movebox:raj-tilak-SVN8FpCXC98.json  200  title, poster, backdrop, synopsis
```

## Known limits

- The deployed service must be redeployed before the app can show Movebox data.
- The service parses the public Movebox home page. In the local run only the movies catalog returned items; series and anime catalogs were empty because the home page sections were not classified as series.
- Catalog posters are often `null` because the page loads images lazily; detail pages do return the poster.
- Addon search from the app uses the path form `/catalog/<type>/<id>/search=<q>.json`, but the service only reads `?search=`. Stremio addon search therefore does not work against this service; the native provider handles search.
- Catalog items are a snapshot of the public home page, not a full site search.
