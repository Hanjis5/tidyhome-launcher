package com.tidyhome.launcher.data

import androidx.core.app.NotificationCompat
import com.tidyhome.launcher.model.LauncherTheme

/**
 * Ensures any notification posted by TidyHome uses the active theme's primary accent color.
 */
object NotificationThemeHelper {

    fun parseAccentArgb(hex: String, fallback: Int = 0xFFF5A623.toInt()): Int {
        val cleaned = hex.trim().removePrefix("#")
        return when (cleaned.length) {
            6 -> ("FF$cleaned").toLongOrNull(16)?.toInt() ?: fallback
            8 -> cleaned.toLongOrNull(16)?.toInt() ?: fallback
            else -> fallback
        }
    }

    fun applyThemeAccent(
        builder: NotificationCompat.Builder,
        theme: LauncherTheme,
    ): NotificationCompat.Builder =
        builder.setColor(parseAccentArgb(theme.colors.primaryHex))
}
