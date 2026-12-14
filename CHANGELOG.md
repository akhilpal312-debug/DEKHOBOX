# Changelog

## DEKHO BOX 1.5.0

Support (Donate) release. Install over 1.4.0; the signing key is the same.

- The top bar now has two action buttons on the right: Support (heart) and Notifications. The profile button is removed from the header.
- New Support sheet: it opens only when you tap the heart. It shows an animated pleading emoji, a short message, and a "Donate via UPI" button that reveals the UPI QR code.
- The emotion message and the emoji change slowly while the sheet is open, so the screen does not look frozen. With reduced motion on, the emoji stays still.
- Animated emoji are real Lottie files from Google's Noto Emoji Animation set (CC BY 4.0), about 230 KB in total. If a file cannot be read, a drawn sad face is used instead of an empty box.
- The QR code is shown from the bundled image, so the app makes no fake code. You can save it as a PNG or share it to another app.
- The app never handles a payment. It does not read payment details, does not confirm a payment, and cannot see if you paid. Payment happens inside your own UPI app.
- New in this build: on every 5th cold launch a small popup shows the same UPI QR with a short note. One tap on "Not now" closes it. It never shows twice in one launch, and returning from the background does not count as a launch.
- The Support sheet never opens by itself and never repeats.

## DEKHO BOX 1.4.0

Movebox metadata provider release. Install over 1.3.1; the signing key is the same.

- New built-in "Movebox Metadata" provider. It adds catalogs, search results and detail pages for movies, series and anime from the Movebox metadata service. It is metadata only: it never returns streams, downloads or DRM keys.
- Search now includes Movebox results with the other providers, and the provider chip filter can show only Movebox.
- New "Recommended" card in Settings, Plugins, Stremio Addons, with one tap to install the Movebox Stremio addon URL. Once installed, its catalogs appear on Home and Anime through the existing addon system.
- Provider responses are cached in memory for 5 minutes, so Home, search and detail screens do not repeat the same request.
- A slow or offline Movebox service now returns empty results instead of an error, and cannot block the other providers.
- Detail lookups now ask a native metadata provider before the generic custom-id fallback, so Movebox detail pages show the real title, synopsis, genres, poster and backdrop.
- Movebox page titles are cleaned: the site's "Watch ... Streaming Online on Movebox" wrapper is removed.

## DEKHO BOX 1.3.1

Search, Home and profile customization release. Install over 1.3.0; the signing key is the same.

- Instant search: results now start while you type, after a 200 ms pause. You no longer need to press Enter or tap the search button.
- Search looks in all enabled providers and addons at the same time, shows results as each one answers, and drops answers for an old query when the text changes.
- Repeated searches in the same session answer from a small in-memory cache.
- Every result row now shows the provider that supplied it, and provider chips filter the list when more than one provider has results.
- "May you like" now uses normal 2:3 poster cards (132 dp wide) instead of two full-width cards.
- New blurred hero background: the artwork of the poster page that is on screen now sits behind the Home feed, and it changes with the banner.
- All bundled profile scenes, avatars and banners are free. The Buy Me a Coffee buttons, receipt claim rows, claim dialog, supporter tease cards and support rows are removed.
- Profile studio has a "Customize Profile" section with a Reset button next to the live preview.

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
