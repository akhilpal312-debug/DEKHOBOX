# DEKHO BOX rebrand report

## Source and licence

- Base project: **Euthopiar 1.8.1** (GPL-3.0), supplied as `Euthopiar-1.8.1.zip` in the DEKHO BOX Google Drive folder.
- Licence: GNU GPL v3.0 is kept in `LICENSE`. Original copyright and open-source notices are kept. DEKHO BOX does not claim ownership of third-party code.

## New identity

| Item | Value |
| --- | --- |
| App name | DEKHO BOX |
| Package ID / namespace | `com.akhil.dekhobox` |
| Core module namespace | `com.akhil.dekhobox.core` |
| Developer | Akhil Pal |
| Version | 1.0.0 (versionCode 1) |
| Signing | `keystore/dekhobox-release.jks`, see [RELEASE_SIGNING.md](RELEASE_SIGNING.md) |

## Changed files

- Kotlin packages moved from `com/euthopiar/**` to `app/.../com/akhil/dekhobox/**` and `core/.../com/akhil/dekhobox/core/**` (main and test sources).
- `app/build.gradle.kts`, `core/build.gradle.kts`, `settings.gradle.kts`, `gradle/libs.versions.toml`, `gradle.properties`, `app/proguard-rules.pro`, `core/consumer-rules.pro`.
- `app/src/main/AndroidManifest.xml`, `app/src/main/res/values/*`, `res/mipmap-*`, `res/drawable/*`, `res/raw/dekho_box_splash.mp4`.
- Splash and branding code: `ui/splash/AppIgnitionSequence.kt`, `ui/settings/pages/AboutSettingsPage.kt`, `ui/settings/SettingsRootScreen.kt`, `ui/settings/search/SettingsSearch.kt`.
- Google sign-in removal: `data/sync/supabase/SupabaseSyncManager.kt`, `ui/onboarding/OnboardingScreen.kt`, `ui/gifts/GiftBoxScreen.kt`, deleted `ui/settings/components/GoogleCloudAccountCard.kt`, `res/drawable/ic_google_logo.xml`.
- Profiles: `data/profile/UserProfile.kt`, new assets `assets/profiles/lorelei_1..4.webp`, `openpeeps_1..4.webp`.
- Documentation: `README.md`, `CHANGELOG.md`, `docs/BUILD.md`, `docs/RELEASE_SIGNING.md`, this report.
- Website: `index.html` and `App logo/` assets.

## What changed

- Package, Kotlin/Java packages, app label, theme names, class names, preference keys, notification channels and deep-link schemes renamed to DEKHO BOX.
- Launcher icon, adaptive icon (foreground, background, monochrome), in-app logo and About hero brand use the approved logo.
- Splash flow plays the supplied `dekho_box_splash.mp4` (1080x1920, 6 s, 60 fps) with Media3 ExoPlayer from `res/raw`. It is centred, keeps its aspect ratio and works offline. A static logo splash sits behind it. A watchdog releases the splash if playback stalls.
- Developer section in Settings → About shows the supplied photograph and the name Akhil Pal.
- Google sign-in removed: onboarding button and flow, Settings Google Cloud card, Credential Manager, Google One Tap, legacy Google Sign-In, Google auth dependencies. Onboarding now goes straight to profile creation.
- Gift screen no longer starts a Google sign-in. Cloud sync is unavailable in this version.
- Donation pop-up, donation QR, Buy Me a Coffee links and About support rows removed.
- Update checker points to the DEKHO BOX GitHub repository.
- Eight bundled DiceBear avatars added (Lorelei by Lisa Wischofsky, Open Peeps by Pablo Stanley, CC0 1.0).
- Release signing set up with a dedicated keystore. R8 minification is disabled for release builds so the signed build completes on low-memory build machines.

## Removed features

- Google account sign-in and Google cloud sync (Supabase session sign-in).
- Donation reminder pop-up, Buy Me a Coffee links, donation QR, About support and supporters rows.
- Original launcher icon, logo, marketing screenshots and payment assets.

## Preserved features

Movie, series and anime discovery; search and filters; details, cast, trailer; playback with Media3, HLS, DASH, external players and PiP; downloads; watchlist, playlists, continue watching and history; local profiles with PIN lock, custom photo upload with crop; plugins and addons; Debrid; Trakt and Simkl sync; Android TV companion pairing; backup and restore; settings and accessibility options.

## Known limits and unresolved issues

- Trakt and Simkl OAuth redirect URIs still use the original registered values (`euthopiar://auth/...` and the original GitHub callback). The legacy scheme stays in the manifest so those logins keep working. A fully independent login needs new Trakt and Simkl API apps and new redirect URIs.
- The catalogue proxy, official plugin repository and gift worker are the original project's hosted services. They are kept so catalogue, plugin and gift features keep working.
- Cloud sync, gifts and the supporters wall cannot be used in this version because they need a cloud account.
- Android cannot move data from the original Euthopiar installation. The package ID is new.
- The APK was not installed on a physical device or emulator in this workspace. On-device startup, video playback and profile screens still need a manual test.
- Release builds are not minified. Enable `isMinifyEnabled` for store builds after a build machine with enough memory is available.

## Test record

What was checked in this workspace:

| Test | Result | Evidence |
| --- | --- | --- |
| Debug build | Passed | `./gradlew assembleDebug` → `BUILD SUCCESSFUL` |
| Release APK build | Passed | `app/build/outputs/apk/release/app-release.apk`, 53 MB |
| Release AAB build | Passed | `app/build/outputs/bundle/release/app-release.aab`, 52 MB |
| Package ID | Passed | `aapt2 dump badging`: `com.akhil.dekhobox`, versionCode 1, versionName 1.0.0 |
| App label | Passed | `application-label:'DEKHO BOX'` |
| Release signature | Passed | `apksigner verify --print-certs`: `CN=Akhil Pal, OU=DEKHO BOX, O=DEKHO BOX` |
| Splash video packaged | Passed | `aapt2 dump resources`: `raw/dekho_box_splash` |
| Logo and developer photo packaged | Passed | `aapt2 dump resources`: `drawable/app_logo`, `drawable/developer_akhil_pal` |
| Google auth dependencies | Passed by source check | No `com.google.android.gms:play-services-auth`, `androidx.credentials` or `googleid` in the build files |
| Google sign-in code | Passed by source check | No `signInWithGoogle` calls or Credential Manager imports in `app/src` |
| App unit tests | Passed | `:app:testDebugUnitTest` → 496 tests, 0 failed |
| Core unit tests | Passed | `:core:testDebugUnitTest` → 268 tests, 0 failed |
| On-device launch, video playback, profile CRUD | Not tested | No device or emulator in this workspace |
