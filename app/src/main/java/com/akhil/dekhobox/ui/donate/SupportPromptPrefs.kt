package com.akhil.dekhobox.ui.donate

import android.content.Context

/**
 * Counts cold app launches for the optional support popup.
 *
 * The popup appears on every 5th launch only. A warm start (rotation, restore, return from
 * background) never counts and never shows it.
 */
object SupportPromptPrefs {

    /** One popup after this many cold launches. */
    const val LAUNCHES_PER_PROMPT = 5

    private const val PREFS = "dekhobox_support_prompt"
    private const val KEY_COUNT = "cold_launch_count"

    /**
     * Adds one to the cold launch counter and returns true when this launch should show
     * the support popup.
     */
    fun registerLaunch(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val count = prefs.getInt(KEY_COUNT, 0) + 1
        prefs.edit().putInt(KEY_COUNT, count).apply()
        return count % LAUNCHES_PER_PROMPT == 0
    }
}
