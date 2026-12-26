package com.tidyhome.launcher.data

import com.tidyhome.launcher.model.DockStyle
import com.tidyhome.launcher.model.IconShapeStyle
import com.tidyhome.launcher.model.IconTintMode
import com.tidyhome.launcher.model.LauncherTheme
import com.tidyhome.launcher.model.PageIndicatorStyle
import com.tidyhome.launcher.model.ThemeColors
import com.tidyhome.launcher.model.ThemeDock
import com.tidyhome.launcher.model.ThemeFontFamily
import com.tidyhome.launcher.model.ThemeFontWeight
import com.tidyhome.launcher.model.ThemeGrid
import com.tidyhome.launcher.model.ThemeIcons
import com.tidyhome.launcher.model.ThemeLabels
import com.tidyhome.launcher.model.ThemePageLayout
import com.tidyhome.launcher.model.ThemeTypography
import com.tidyhome.launcher.model.ThemeWallpaper

/**
 * Bundled Phase 1 themes: Dark, Light, Colorful, and Minimal.
 * Every theme uses the exact same LauncherTheme schema as imported/exported theme files.
 */
object BundledThemes {

    val obsidianDark = LauncherTheme(
        id = "obsidian-dark",
        name = "Obsidian Dark",
        description = "Deep slate canvas with indigo accents, squircle icons, and a floating glass dock.",
        author = "TidyHome",
        category = "Dark",
        isDark = true,
        colors = ThemeColors(
            backgroundHex = "#0A0F1D",
            backgroundGradientEndHex = "#18223C",
            surfaceHex = "#162038",
            primaryHex = "#818CF8",
            accentHex = "#38BDF8",
            onBackgroundHex = "#F8FAFC",
            onSurfaceMutedHex = "#94A3B8",
            dockBackgroundHex = "#182238",
            dockBorderHex = "#334155",
            drawerBackgroundHex = "#0D1324",
            indicatorActiveHex = "#818CF8",
            indicatorInactiveHex = "#475569",
            badgeSurfaceHex = "#1E293B",
        ),
        typography = ThemeTypography(
            fontFamily = ThemeFontFamily.SYSTEM_SANS,
            labelSizeSp = 11.5f,
            labelWeight = ThemeFontWeight.MEDIUM,
            labelLetterSpacingSp = 0.1f,
            headerSizeSp = 20f,
        ),
        icons = ThemeIcons(
            shape = IconShapeStyle.SQUIRCLE,
            sizeDp = 54f,
            tintMode = IconTintMode.ORIGINAL,
            tintColorHex = "#818CF8",
            tintAlpha = 0f,
            containerBackgroundHex = "#1E293B",
            containerBackgroundAlpha = 0.25f,
            borderWidthDp = 0f,
            borderColorHex = "#334155",
        ),
        labels = ThemeLabels(
            showHomeLabels = true,
            showDrawerLabels = true,
            maxLines = 1,
            shadowEnabled = true,
            uppercase = false,
        ),
        dock = ThemeDock(
            style = DockStyle.FLOATING_PILL,
            cornerRadiusDp = 28f,
            horizontalMarginDp = 16f,
            verticalPaddingDp = 12f,
            opacity = 0.78f,
            showLabels = false,
            borderWidthDp = 1f,
        ),
        grid = ThemeGrid(
            columns = 4,
            rows = 5,
            horizontalSpacingDp = 10f,
            verticalSpacingDp = 14f,
            pageHorizontalPaddingDp = 18f,
            pageTopPaddingDp = 10f,
            pageBottomPaddingDp = 10f,
            dockIconCount = 4,
        ),
        wallpaper = ThemeWallpaper(
            useSystemWallpaper = true,
            tintColorHex = "#0A0F1D",
            tintAlpha = 0.45f,
            homeBlurRadiusDp = 0f,
            drawerBlurRadiusDp = 16f,
        ),
        pageLayout = ThemePageLayout(
            indicatorStyle = PageIndicatorStyle.DOTS,
            showHeaderClock = true,
            pageCardCornerRadiusDp = 28f,
            pageCardBackgroundAlpha = 0f,
        ),
    )

    val paperLight = LauncherTheme(
        id = "paper-light",
        name = "Paper Light",
        description = "Warm daylight palette with soft circle icons, crisp serif headers, and a clean full-width dock.",
        author = "TidyHome",
        category = "Light",
        isDark = false,
        colors = ThemeColors(
            backgroundHex = "#F8F6F1",
            backgroundGradientEndHex = "#ECE7DC",
            surfaceHex = "#FFFFFF",
            primaryHex = "#2563EB",
            accentHex = "#0D9488",
            onBackgroundHex = "#1E293B",
            onSurfaceMutedHex = "#64748B",
            dockBackgroundHex = "#FFFFFF",
            dockBorderHex = "#E2E8F0",
            drawerBackgroundHex = "#F5F2EB",
            indicatorActiveHex = "#2563EB",
            indicatorInactiveHex = "#CBD5E1",
            badgeSurfaceHex = "#E2E8F0",
        ),
        typography = ThemeTypography(
            fontFamily = ThemeFontFamily.SERIF,
            labelSizeSp = 11.5f,
            labelWeight = ThemeFontWeight.MEDIUM,
            labelLetterSpacingSp = 0.0f,
            headerSizeSp = 21f,
        ),
        icons = ThemeIcons(
            shape = IconShapeStyle.CIRCLE,
            sizeDp = 52f,
            tintMode = IconTintMode.ORIGINAL,
            tintColorHex = "#2563EB",
            tintAlpha = 0f,
            containerBackgroundHex = "#FFFFFF",
            containerBackgroundAlpha = 0.65f,
            borderWidthDp = 0.5f,
            borderColorHex = "#E2E8F0",
        ),
        labels = ThemeLabels(
            showHomeLabels = true,
            showDrawerLabels = true,
            maxLines = 1,
            shadowEnabled = false,
            uppercase = false,
        ),
        dock = ThemeDock(
            style = DockStyle.FULL_BAR,
            cornerRadiusDp = 24f,
            horizontalMarginDp = 12f,
            verticalPaddingDp = 12f,
            opacity = 0.88f,
            showLabels = true,
            borderWidthDp = 1f,
        ),
        grid = ThemeGrid(
            columns = 4,
            rows = 5,
            horizontalSpacingDp = 12f,
            verticalSpacingDp = 16f,
            pageHorizontalPaddingDp = 18f,
            pageTopPaddingDp = 12f,
            pageBottomPaddingDp = 10f,
            dockIconCount = 4,
        ),
        wallpaper = ThemeWallpaper(
            useSystemWallpaper = true,
            tintColorHex = "#F8F6F1",
            tintAlpha = 0.62f,
            homeBlurRadiusDp = 6f,
            drawerBlurRadiusDp = 18f,
        ),
        pageLayout = ThemePageLayout(
            indicatorStyle = PageIndicatorStyle.BAR,
            showHeaderClock = true,
            pageCardCornerRadiusDp = 24f,
            pageCardBackgroundAlpha = 0.22f,
        ),
    )

    val chromaPop = LauncherTheme(
        id = "chroma-pop",
        name = "Chroma Pop",
        description = "Playful gradient tint with coral & teal highlights, teardrop icons, and bold rounded labels.",
        author = "TidyHome",
        category = "Colorful",
        isDark = true,
        colors = ThemeColors(
            backgroundHex = "#1B123F",
            backgroundGradientEndHex = "#0F4C5C",
            surfaceHex = "#2A1B5E",
            primaryHex = "#FF6B6B",
            accentHex = "#2EC4B6",
            onBackgroundHex = "#FFFFFF",
            onSurfaceMutedHex = "#C4B5FD",
            dockBackgroundHex = "#2D1E5F",
            dockBorderHex = "#FF6B6B",
            drawerBackgroundHex = "#1A103D",
            indicatorActiveHex = "#FFBF69",
            indicatorInactiveHex = "#6D5CAE",
            badgeSurfaceHex = "#3B2878",
        ),
        typography = ThemeTypography(
            fontFamily = ThemeFontFamily.ROUNDED,
            labelSizeSp = 12f,
            labelWeight = ThemeFontWeight.SEMIBOLD,
            labelLetterSpacingSp = 0.2f,
            headerSizeSp = 22f,
        ),
        icons = ThemeIcons(
            shape = IconShapeStyle.TEARDROP,
            sizeDp = 56f,
            tintMode = IconTintMode.PASTEL_WASH,
            tintColorHex = "#FFBF69",
            tintAlpha = 0.14f,
            containerBackgroundHex = "#FFFFFF",
            containerBackgroundAlpha = 0.12f,
            borderWidthDp = 1f,
            borderColorHex = "#2EC4B6",
        ),
        labels = ThemeLabels(
            showHomeLabels = true,
            showDrawerLabels = true,
            maxLines = 1,
            shadowEnabled = true,
            uppercase = false,
        ),
        dock = ThemeDock(
            style = DockStyle.BORDERED_CARD,
            cornerRadiusDp = 30f,
            horizontalMarginDp = 14f,
            verticalPaddingDp = 12f,
            opacity = 0.80f,
            showLabels = false,
            borderWidthDp = 1.5f,
        ),
        grid = ThemeGrid(
            columns = 4,
            rows = 5,
            horizontalSpacingDp = 10f,
            verticalSpacingDp = 14f,
            pageHorizontalPaddingDp = 16f,
            pageTopPaddingDp = 10f,
            pageBottomPaddingDp = 10f,
            dockIconCount = 4,
        ),
        wallpaper = ThemeWallpaper(
            useSystemWallpaper = false,
            tintColorHex = "#1B123F",
            tintAlpha = 0.65f,
            homeBlurRadiusDp = 0f,
            drawerBlurRadiusDp = 20f,
        ),
        pageLayout = ThemePageLayout(
            indicatorStyle = PageIndicatorStyle.NUMBERS,
            showHeaderClock = true,
            pageCardCornerRadiusDp = 28f,
            pageCardBackgroundAlpha = 0.12f,
        ),
    )

    val zenMinimal = LauncherTheme(
        id = "zen-minimal",
        name = "Zen Minimal",
        description = "Distraction-free monochrome icons, hidden home labels, generous breathing room, transparent dock.",
        author = "TidyHome",
        category = "Minimal",
        isDark = true,
        colors = ThemeColors(
            backgroundHex = "#111113",
            backgroundGradientEndHex = "#18181B",
            surfaceHex = "#1C1C1F",
            primaryHex = "#E4E4E7",
            accentHex = "#A1A1AA",
            onBackgroundHex = "#FAFAFA",
            onSurfaceMutedHex = "#71717A",
            dockBackgroundHex = "#18181B",
            dockBorderHex = "#27272A",
            drawerBackgroundHex = "#111113",
            indicatorActiveHex = "#FAFAFA",
            indicatorInactiveHex = "#3F3F46",
            badgeSurfaceHex = "#27272A",
        ),
        typography = ThemeTypography(
            fontFamily = ThemeFontFamily.MONOSPACE,
            labelSizeSp = 10.5f,
            labelWeight = ThemeFontWeight.NORMAL,
            labelLetterSpacingSp = 0.6f,
            headerSizeSp = 17f,
        ),
        icons = ThemeIcons(
            shape = IconShapeStyle.ROUNDED_SQUARE,
            sizeDp = 48f,
            tintMode = IconTintMode.MONOCHROME_TINT,
            tintColorHex = "#E4E4E7",
            tintAlpha = 0.72f,
            containerBackgroundHex = "#27272A",
            containerBackgroundAlpha = 0.55f,
            borderWidthDp = 0.5f,
            borderColorHex = "#3F3F46",
        ),
        labels = ThemeLabels(
            showHomeLabels = false,
            showDrawerLabels = true,
            maxLines = 1,
            shadowEnabled = false,
            uppercase = true,
        ),
        dock = ThemeDock(
            style = DockStyle.TRANSPARENT,
            cornerRadiusDp = 20f,
            horizontalMarginDp = 20f,
            verticalPaddingDp = 12f,
            opacity = 0.0f,
            showLabels = false,
            borderWidthDp = 0f,
        ),
        grid = ThemeGrid(
            columns = 4,
            rows = 5,
            horizontalSpacingDp = 16f,
            verticalSpacingDp = 20f,
            pageHorizontalPaddingDp = 24f,
            pageTopPaddingDp = 16f,
            pageBottomPaddingDp = 16f,
            dockIconCount = 4,
        ),
        wallpaper = ThemeWallpaper(
            useSystemWallpaper = true,
            tintColorHex = "#111113",
            tintAlpha = 0.68f,
            homeBlurRadiusDp = 10f,
            drawerBlurRadiusDp = 22f,
        ),
        pageLayout = ThemePageLayout(
            indicatorStyle = PageIndicatorStyle.BAR,
            showHeaderClock = true,
            pageCardCornerRadiusDp = 20f,
            pageCardBackgroundAlpha = 0f,
        ),
    )

    val all: List<LauncherTheme> = listOf(
        obsidianDark,
        paperLight,
        chromaPop,
        zenMinimal,
    )

    fun byId(id: String): LauncherTheme? = all.firstOrNull { it.id == id }
}
