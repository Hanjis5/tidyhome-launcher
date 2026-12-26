package com.tidyhome.launcher.data

import com.tidyhome.launcher.model.LauncherTheme
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Locale

sealed class ThemeImportResult {
    data class Success(val theme: LauncherTheme) : ThemeImportResult()
    data class Failure(val reason: String) : ThemeImportResult()
}

/**
 * Serializes, deserializes, and validates `.tidytheme.json` files.
 */
object ThemeSerializer {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = false
    }

    private val hexColorRegex = Regex("^#([0-9a-fA-F]{6}|[0-9a-fA-F]{8})$")

    fun encode(theme: LauncherTheme): String = json.encodeToString(theme)

    fun decodeAndValidate(rawJson: String): ThemeImportResult {
        if (rawJson.isBlank()) {
            return ThemeImportResult.Failure("Theme file is empty.")
        }
        val parsed = try {
            json.decodeFromString<LauncherTheme>(rawJson)
        } catch (e: Exception) {
            return ThemeImportResult.Failure("Invalid theme JSON: ${e.message?.lineSequence()?.firstOrNull() ?: "parse error"}")
        }

        val validationError = validate(parsed)
        if (validationError != null) {
            return ThemeImportResult.Failure(validationError)
        }
        return ThemeImportResult.Success(parsed)
    }

    fun validate(theme: LauncherTheme): String? {
        if (theme.schemaVersion > LauncherTheme.CURRENT_SCHEMA_VERSION) {
            return "Theme requires newer schema v${theme.schemaVersion} (app supports v${LauncherTheme.CURRENT_SCHEMA_VERSION})."
        }
        if (theme.id.isBlank()) return "Theme id cannot be empty."
        if (theme.name.isBlank()) return "Theme name cannot be empty."
        if (theme.grid.columns !in 3..6) return "Grid columns must be between 3 and 6."
        if (theme.grid.rows !in 3..8) return "Grid rows must be between 3 and 8."
        if (theme.grid.dockIconCount !in 0..6) return "Dock icon count must be between 0 and 6."
        if (theme.icons.sizeDp !in 32f..76f) return "Icon size must be between 32dp and 76dp."
        if (theme.wallpaper.tintAlpha !in 0f..1f) return "Wallpaper tint alpha must be between 0.0 and 1.0."

        val hexFields = listOf(
            "colors.backgroundHex" to theme.colors.backgroundHex,
            "colors.backgroundGradientEndHex" to theme.colors.backgroundGradientEndHex,
            "colors.surfaceHex" to theme.colors.surfaceHex,
            "colors.primaryHex" to theme.colors.primaryHex,
            "colors.accentHex" to theme.colors.accentHex,
            "colors.onBackgroundHex" to theme.colors.onBackgroundHex,
            "colors.dockBackgroundHex" to theme.colors.dockBackgroundHex,
            "colors.drawerBackgroundHex" to theme.colors.drawerBackgroundHex,
            "wallpaper.tintColorHex" to theme.wallpaper.tintColorHex,
            "icons.tintColorHex" to theme.icons.tintColorHex,
        )
        for ((field, value) in hexFields) {
            if (!hexColorRegex.matches(value)) {
                return "Invalid hex color '$value' in $field (expected #RRGGBB or #AARRGGBB)."
            }
        }
        return null
    }

    fun suggestedFileName(theme: LauncherTheme): String {
        val slug = theme.name.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifBlank { "custom-theme" }
        return "$slug${LauncherTheme.FILE_EXTENSION}"
    }
}
