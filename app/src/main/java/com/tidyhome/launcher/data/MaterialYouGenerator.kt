package com.tidyhome.launcher.data

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Color
import android.os.Build
import com.tidyhome.launcher.model.DockStyle
import com.tidyhome.launcher.model.IconShapeStyle
import com.tidyhome.launcher.model.IconTintMode
import com.tidyhome.launcher.model.LauncherTheme
import com.tidyhome.launcher.model.PageIndicatorStyle
import com.tidyhome.launcher.model.SearchBarStyle
import com.tidyhome.launcher.model.ThemeColors
import com.tidyhome.launcher.model.ThemeDock
import com.tidyhome.launcher.model.ThemeFontFamily
import com.tidyhome.launcher.model.ThemeFontWeight
import com.tidyhome.launcher.model.ThemeGrid
import com.tidyhome.launcher.model.ThemeIcons
import com.tidyhome.launcher.model.ThemeLabels
import com.tidyhome.launcher.model.ThemePageLayout
import com.tidyhome.launcher.model.ThemeSearchBar
import com.tidyhome.launcher.model.ThemeTypography
import com.tidyhome.launcher.model.ThemeWallpaper
import java.util.Locale

/**
 * Generates a full LauncherTheme dynamically on-device from the user's current
 * system wallpaper colors (API 27+ WallpaperColors) with zero network access.
 *
 * Uses the exact same LauncherTheme schema as every bundled and imported theme —
 * no special-case rendering code anywhere.
 */
object MaterialYouGenerator {

    const val THEME_ID = "material-you-dynamic"

    fun generateFromWallpaper(context: Context): LauncherTheme {
        val wallpaperColors = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            runCatching {
                WallpaperManager.getInstance(context).getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
            }.getOrNull()
        } else null

        val primaryArgb = wallpaperColors?.primaryColor?.toArgb()
            ?: runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    context.getColor(android.R.color.system_accent1_400)
                } else 0xFF60A5FA.toInt()
            }.getOrDefault(0xFF60A5FA.toInt())

        val secondaryArgb = wallpaperColors?.secondaryColor?.toArgb()
            ?: shiftHue(primaryArgb, 28f)

        val isDark = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1 && wallpaperColors != null) {
            (wallpaperColors.colorHints and android.app.WallpaperColors.HINT_SUPPORTS_DARK_TEXT) == 0
        } else true

        val bgArgb = if (isDark) darken(primaryArgb, 0.14f) else lighten(primaryArgb, 0.92f)
        val bgEndArgb = if (isDark) darken(secondaryArgb, 0.20f) else lighten(secondaryArgb, 0.85f)
        val surfaceArgb = if (isDark) darken(primaryArgb, 0.22f) else 0xFFFFFFFF.toInt()
        val accentArgb = if (isDark) lighten(secondaryArgb, 0.25f) else darken(secondaryArgb, 0.72f)
        val textArgb = if (isDark) 0xFFF4F7FB.toInt() else 0xFF1A2230.toInt()
        val mutedArgb = if (isDark) 0xFFB8C4D4.toInt() else 0xFF5A6577.toInt()
        val onPrimaryArgb = if (isColorLight(primaryArgb)) 0xFF101828.toInt() else 0xFFFFFFFF.toInt()

        return LauncherTheme(
            schemaVersion = LauncherTheme.CURRENT_SCHEMA_VERSION,
            id = THEME_ID,
            name = "Material You",
            description = "Generated dynamically on-device from your current wallpaper colors.",
            author = "On-Device",
            category = "Dynamic",
            isDark = isDark,
            colors = ThemeColors(
                backgroundHex = toHex(bgArgb),
                backgroundGradientEndHex = toHex(bgEndArgb),
                surfaceHex = toHex(surfaceArgb),
                primaryHex = toHex(primaryArgb),
                onPrimaryHex = toHex(onPrimaryArgb),
                accentHex = toHex(accentArgb),
                onBackgroundHex = toHex(textArgb),
                onSurfaceMutedHex = toHex(mutedArgb),
                dockBackgroundHex = toHex(surfaceArgb),
                dockBorderHex = toHex(primaryArgb),
                drawerBackgroundHex = toHex(bgArgb),
                indicatorActiveHex = toHex(primaryArgb),
                indicatorInactiveHex = toHex(mutedArgb),
                badgeSurfaceHex = toHex(surfaceArgb),
            ),
            typography = ThemeTypography(
                fontFamily = ThemeFontFamily.SYSTEM_SANS,
                labelSizeSp = 11.5f,
                labelWeight = ThemeFontWeight.MEDIUM,
                labelLetterSpacingSp = 0.1f,
                headerSizeSp = 21f,
            ),
            icons = ThemeIcons(
                shape = IconShapeStyle.AURELIA_SQUIRCLE,
                sizeDp = 54f,
                tintMode = IconTintMode.ORIGINAL,
                tintColorHex = toHex(primaryArgb),
                tintAlpha = 0f,
                containerBackgroundHex = toHex(surfaceArgb),
                containerBackgroundAlpha = 0.35f,
                borderWidthDp = 0.5f,
                borderColorHex = toHex(primaryArgb),
            ),
            labels = ThemeLabels(
                showHomeLabels = true,
                showDrawerLabels = true,
                maxLines = 1,
                shadowEnabled = isDark,
                uppercase = false,
            ),
            dock = ThemeDock(
                style = DockStyle.FLOATING_PILL,
                cornerRadiusDp = 28f,
                horizontalMarginDp = 16f,
                verticalPaddingDp = 12f,
                opacity = 0.80f,
                showLabels = false,
                borderWidthDp = 1f,
            ),
            grid = ThemeGrid(
                columns = 4,
                rows = 5,
                horizontalSpacingDp = 12f,
                verticalSpacingDp = 14f,
                pageHorizontalPaddingDp = 18f,
                pageTopPaddingDp = 10f,
                pageBottomPaddingDp = 10f,
                dockIconCount = 4,
            ),
            wallpaper = ThemeWallpaper(
                useSystemWallpaper = true,
                tintColorHex = toHex(bgArgb),
                tintAlpha = 0.36f,
                homeBlurRadiusDp = 0f,
                drawerBlurRadiusDp = 18f,
                recommendedWallpaperId = "wp_material_you",
            ),
            pageLayout = ThemePageLayout(
                indicatorStyle = PageIndicatorStyle.DOTS,
                showHeaderClock = true,
                pageCardCornerRadiusDp = 28f,
                pageCardBackgroundAlpha = 0f,
            ),
            searchBar = ThemeSearchBar(
                style = SearchBarStyle.PILL,
                showOnPage1 = true,
                cornerRadiusDp = 26f,
                backgroundOpacity = 0.78f,
                borderWidthDp = 1f,
            ),
        )
    }

    private fun toHex(argb: Int): String =
        String.format(Locale.US, "#%06X", argb and 0x00FFFFFF)

    private fun darken(argb: Int, factor: Float): Int {
        val r = (Color.red(argb) * factor).toInt().coerceIn(0, 255)
        val g = (Color.green(argb) * factor).toInt().coerceIn(0, 255)
        val b = (Color.blue(argb) * factor).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    private fun lighten(argb: Int, mix: Float): Int {
        val r = (Color.red(argb) + (255 - Color.red(argb)) * mix).toInt().coerceIn(0, 255)
        val g = (Color.green(argb) + (255 - Color.green(argb)) * mix).toInt().coerceIn(0, 255)
        val b = (Color.blue(argb) + (255 - Color.blue(argb)) * mix).toInt().coerceIn(0, 255)
        return Color.rgb(r, g, b)
    }

    private fun shiftHue(argb: Int, delta: Float): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(argb, hsv)
        hsv[0] = (hsv[0] + delta + 360f) % 360f
        return Color.HSVToColor(hsv)
    }

    private fun isColorLight(argb: Int): Boolean {
        val lum = (0.299 * Color.red(argb) + 0.587 * Color.green(argb) + 0.114 * Color.blue(argb)) / 255.0
        return lum > 0.58
    }
}
