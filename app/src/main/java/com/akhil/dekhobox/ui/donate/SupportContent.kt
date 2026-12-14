package com.akhil.dekhobox.ui.donate

/**
 * Static copy and asset references for the optional Support (Donate) feature.
 *
 * Everything here is data only: the app never talks to a payment gateway and never stores
 * payment details. The QR image is bundled in `assets/donate/upi_qr.png`.
 */
object SupportContent {

    /** UPI ID shown under the QR code. It matches the bundled QR image. */
    const val UPI_ID = "6392577370@fam"

    /** Bundled QR image. Replace this file to swap the QR without touching code. */
    const val QR_ASSET_PATH = "donate/upi_qr.png"

    /** Noto animated emoji (CC BY 4.0), see assets/donate/LICENSE_NOTO_EMOJI.txt. */
    val EMOJI_ASSETS = listOf(
        "donate/emoji/1f97a.json", // pleading face
        "donate/emoji/1f622.json", // crying face
        "donate/emoji/1f62d.json", // loudly crying face
        "donate/emoji/1f614.json"  // pensive face
    )

    /** Short note shown under the QR in the popup that appears every 5th launch. */
    const val LAUNCH_POPUP_NOTE =
        "My home situation is a little difficult. I work hard to keep Dekho Box improving and free for everyone. " +
            "If you enjoy the app, a small support would mean a lot to me. \u2764\uFE0F"

    /** How long one emoji stays on screen before the next one fades in. */
    const val EMOJI_ROTATE_MS = 9_000L

    /** How long one support message stays on screen. */
    const val MESSAGE_ROTATE_MS = 11_000L

    /**
     * Gentle, non-pushy support messages. The first one is the primary message and always
     * shows first. Rotation only happens while the sheet is open.
     */
    val MESSAGES = listOf(
        "Enjoying Dekho Box? \uD83E\uDD7A\n\nMy home situation is a little difficult. I work hard to keep this application improving and available for everyone.\n\nIf you enjoy using Dekho Box, your small support would mean a lot to me. \u2764\uFE0F",
        "Dekho Box stays free because of people like you. \uD83E\uDD7A\n\nThere is no pressure at all. Keep watching, keep enjoying. If you ever feel like helping, even a small amount keeps the servers and the updates going. \u2764\uFE0F",
        "A small thank you goes a long way. \uD83E\uDD7A\n\nI build and fix Dekho Box in my own time. If it made your evening better, you can support it. If not, that is completely fine too. \u2764\uFE0F"
    )
}
