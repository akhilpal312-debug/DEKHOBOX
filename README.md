# DEKHO BOX

**DEKHO BOX** is a modern Android app to discover and watch movies, TV series and anime. It has a dark, cinematic interface, local profiles, a watchlist, downloads and plugin-based sources.

- Developer: **Akhil Pal**
- Android package ID: `com.akhil.dekhobox`
- Version: 1.4.0 (versionCode 6)

## What it does

- Browse and search movies, series and anime
- Instant search across every enabled provider and addon while you type
- Built-in Movebox metadata provider for movies, series and anime (catalogs, search, details; no streams)
- Five-tab bottom bar: Home, Search, Anime, Library and Profile
- Free profile scenes, avatars and banners in the profile studio
- Details with cast, ratings, trailer and episodes
- Playback with Media3 ExoPlayer, external players and casting
- Watchlist, playlists, continue watching and watch history
- Downloads for offline viewing
- Local profiles with avatars, a custom photo and optional PIN lock
- Optional Trakt and Simkl sync, and Debrid link services
- Android TV companion pairing

## Screenshots

The screens below are from DEKHO BOX 1.5.0 on a 720x1600 Android phone.

| Home | Search | Anime |
| --- | --- | --- |
| <img src="docs/screenshots/01-home.jpg" width="220" alt="Home screen with the heart and bell icons in the top bar"> | <img src="docs/screenshots/02-search.jpg" width="220" alt="Search screen with trending titles"> | <img src="docs/screenshots/04-anime.jpg" width="220" alt="Anime screen with trending anime series"> |
| **Settings** | **Movie details** | |
| <img src="docs/screenshots/03-settings.jpg" width="220" alt="Settings screen with playback, appearance and integrations"> | <img src="docs/screenshots/05-movie-details.jpg" width="220" alt="Movie details screen with play, watchlist, playlist and download"> | |

## Local profiles, no account needed

You can open the app and use it without any sign-in. Create one or more profiles on the device. Each profile keeps its own avatar, photo, watch history, continue watching and watchlist. Profile data is saved in local storage (SharedPreferences and files).

Google sign-in and Google cloud sync were removed from this build. Cloud sync is not available in this version. Optional Trakt and Simkl accounts work as separate integrations.

## Opening animation

The app plays the approved DEKHO BOX opening animation on launch. The video is bundled in `app/src/main/res/raw/dekho_box_splash.mp4`, so it works offline. A static logo splash is shown if the video cannot play. See [docs/BUILD.md](docs/BUILD.md).

## Build

See [docs/BUILD.md](docs/BUILD.md). Release signing is described in [docs/RELEASE_SIGNING.md](docs/RELEASE_SIGNING.md).

## Download

Signed release APK: [DEKHO-BOX-1.4.0-release.apk](dist/DEKHO-BOX-1.4.0-release.apk).

SHA-256: `71afbb016308f3e78fd772ec1760d2dcf0ad1556e06c4db5dcb6e6d13147ff32`

The app checks GitHub for a new release on launch. When one exists, the APK downloads inside the app and the Android installer opens at once, so the update starts from the app itself. If Android asks for permission to install unknown apps, allow it and come back to the app: the installer opens again by itself.

## Legal use only

DEKHO BOX does not host, stream or share any movie file. It is a player and a catalogue browser. Use it only with content you own, content in the public domain, or content under a licence that allows streaming.

## Credits and licence

DEKHO BOX is a rebranded and modified version of the open-source **Euthopiar** project by TheARCreactorGUY, used under the **GNU General Public License v3.0**. The original copyright notices and the licence are kept. See [LICENSE](LICENSE) and [docs/REBRAND_REPORT.md](docs/REBRAND_REPORT.md).

Third-party assets and notices:

- Launcher icon and logo: supplied by the DEKHO BOX project owner.
- Avatar style **Lorelei** by Lisa Wischofsky, **Open Peeps** by Pablo Stanley, via DiceBear. Both collections are released under CC0 1.0. The PNG files were generated from the DiceBear API and bundled in `app/src/main/assets/profiles/`.
- Application libraries: Apache 2.0 and MIT licensed components listed in the in-app About screen and in the project licences.

If you share a changed version, you must share its source under the same licence.
