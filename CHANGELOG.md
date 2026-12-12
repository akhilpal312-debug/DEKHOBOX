# Changelog

## DEKHO BOX 1.3.0

Navigation and update release. Install over 1.2.0; the signing key is the same.

- Bottom bar now has five tabs: Home, Search, Anime, Library and Profile. Search moves to the second slot, the new Anime tab takes the store slot, and Profile takes the last slot.
- New Anime tab: it lists the anime catalogue and opens details in one tap.
- Home banner is a wide 16:9 banner again, and it scrolls to the next item by itself.
- Top 10 now sits in the middle of the Home rows.
- "May you like" shows two posters at a time and scrolls sideways.
- Update install fix: after you allow "Install unknown apps" in Settings and come back, the installer opens by itself. You do not need to tap install again.

## DEKHO BOX 1.2.0

Home redesign and in-app update release. Install over 1.1.0; the signing key is the same.

- New Home layout: category pills on top, a large centred poster card with dimmed neighbours, title, meta line and rating capsule below it, and a two-column "May you like" poster grid.
- Home header: user profile on the left, 𝔇𝔢𝔨𝔬𝔟𝔬𝔵 wordmark in the centre, notification bell on the right. The bell shows an accent dot when an update is available and opens the update sheet.
- Update install now runs inside the app: the release APK downloads in the background and the Android installer opens automatically, so there is no trip to the browser.

## DEKHO BOX 1.1.0

UI refresh release. Install over 1.0.0; the signing key is the same.

- New opening animation video, bundled offline (replaces the old animation).
- New launcher icon, adaptive icon, monochrome icon and in-app logo from the supplied artwork.
- New theme across every screen: warm ember accent, softer charcoal surfaces, larger corner radii and the Inter typeface.
- Home header title now uses the fraktur 𝔇𝔢𝔨𝔬𝔟𝔬𝔵 wordmark.
- Onboarding button now reads "Explore Dekobox".
- Setup tour: the provider-install step now scrolls the Plugins row into view, so the guide reaches the plugin installation screen every time.

## DEKHO BOX 1.0.0

First DEKHO BOX release. Based on Euthopiar 1.8.1.

- New identity: package `com.akhil.dekhobox`, app name DEKHO BOX, developer Akhil Pal.
- New launcher icon, adaptive icon, in-app logo and About branding from the supplied assets.
- Startup opening animation from the supplied video, played offline with Media3. Static logo fallback and watchdog.
- Google sign-in and Google cloud sync removed. The app starts without any login.
- Local profiles: create, edit, delete, switch, PIN lock, avatars, custom photo upload with crop.
- Added eight bundled DiceBear avatars (Lorelei and Open Peeps, CC0 1.0).
- Developer section with the supplied photograph.
- Donation prompts and links to the previous developer removed.
- Update checker points to the DEKHO BOX GitHub repository.
- Release signing set up with a dedicated keystore.
- Unit tests fixed for the new branding; leftover donation preference code and old Euthopiar file names removed.
