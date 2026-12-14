# Support (Donate) feature

Optional support screen in the top bar. It is metadata-free and payment-free: the app only
shows a QR image and never handles a payment.

## Where it lives

| File | Role |
| --- | --- |
| `app/src/main/java/com/akhil/dekhobox/ui/components/TopHeaderBar.kt` | Two right-hand actions: Support (heart) and Notifications. The profile button is gone; a matching spacer keeps the wordmark centred. |
| `ui/donate/DonateSheet.kt` | The sheet: title, animated emoji, rotating message, "Donate via UPI" button, close row. |
| `ui/donate/AnimatedSupportEmoji.kt` | Lottie playback plus asset rotation. Falls back to a drawn sad face when an animation cannot be read. |
| `ui/donate/UpiQrPanel.kt` | QR card, "Scan to Support" heading, Save and Share actions. |
| `ui/donate/SupportContent.kt` | Messages, UPI ID, asset paths, rotation timings. |
| `ui/donate/SupportLaunchPopup.kt` | Small popup with the QR and a short note, shown on every 5th launch. |
| `ui/donate/SupportPromptPrefs.kt` | Persisted cold-launch counter (one popup per 5 launches). |
| `app/src/main/assets/donate/upi_qr.png` | The UPI QR image that is shown. |
| `app/src/main/assets/donate/emoji/*.json` | Noto animated emoji (Lottie JSON). |
| `app/src/main/assets/donate/LICENSE_NOTO_EMOJI.txt` | CC BY 4.0 attribution. |

## Swap the QR image

1. Replace `app/src/main/assets/donate/upi_qr.png` with the new image (PNG, square).
2. If the UPI ID changed, update `SupportContent.UPI_ID`.
3. Rebuild. No code change is needed.

The QR is decoded from the bundled file at runtime. If the file is missing or unreadable, the
panel shows a clear message and disables Save and Share. The app never draws a QR from text.

## Assets and licence

Animated emoji come from Google's Noto Emoji Animation set, obtained through
`https://github.com/quarrel/noto-emoji-dotlottie` and licensed CC BY 4.0. Four files are
bundled (~230 KB): 1f97a (pleading), 1f622 (crying), 1f62d (loudly crying), 1f614 (pensive).
The Telemoji repository was not used: its emoji files are gzipped `.tgs` and their licence is
not stated, so they cannot be shipped safely.

## Payment limits

- The app does not start a payment intent, read payment details, or store anything financial.
- There is no way for the app to confirm a payment, so it never claims success.
- Save uses the system file picker (no storage permission). Share uses `FileProvider` from
  `cacheDir/donate/`, declared in `res/xml/file_paths.xml`.
- The sheet opens only on tap. It never opens on launch and never repeats.

## The 5-launch popup

`SupportPromptPrefs.registerLaunch()` runs once per cold start in `MainActivity.onCreate`,
only when `savedInstanceState == null`. It adds one to a counter in the
`dekhobox_support_prompt` preferences file and returns true when the counter reaches a multiple
of 5. `SupportLaunchPopup` then shows the same bundled QR with a short note after the splash
finishes. "Not now" closes it for that launch.

The popup is not a sheet, so it does not depend on the player or navigation state. It shows the
QR directly, so there is one tap fewer than in the sheet.
