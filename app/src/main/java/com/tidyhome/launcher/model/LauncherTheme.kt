package com.tidyhome.launcher.model

import kotlinx.serialization.Serializable

/**
 * Single structured theme schema for TidyHome.
 * Drives colors, fonts, icon shape/tint, labels, dock style, grid spacing,
 * wallpaper tint/blur, and page layout across Home, Dock, Drawer, and Theme Gallery.
 *
 * Themes are exported and imported directly as `.tidytheme.json` files.
 */
@Serializable
data class LauncherTheme(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val id: String,
    val name: String,
    val description: String = "",
    val author: String = "TidyHome",
    val category: String = "Custom",
    val isDark: Boolean = true,
    val colors: ThemeColors = ThemeColors(),
    val typography: ThemeTypography = ThemeTypography(),
    val icons: ThemeIcons = ThemeIcons(),
    val labels: ThemeLabels = ThemeLabels(),
    val dock: ThemeDock = ThemeDock(),
    val grid: ThemeGrid = ThemeGrid(),
    val wallpaper: ThemeWallpaper = ThemeWallpaper(),
    val pageLayout: ThemePageLayout = ThemePageLayout(),
    val searchBar: ThemeSearchBar = ThemeSearchBar(),
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 2
        const val FILE_EXTENSION = ".tidytheme.json"
    }
}

@Serializable
data class ThemeColors(
    val backgroundHex: String = "#0B1020",
    val backgroundGradientEndHex: String = "#161E35",
    val surfaceHex: String = "#161E35",
    val primaryHex: String = "#818CF8",
    val onPrimaryHex: String? = null,
    val accentHex: String = "#38BDF8",
    val onBackgroundHex: String = "#F1F5F9",
    val onSurfaceMutedHex: String = "#94A3B8",
    val dockBackgroundHex: String = "#1E293B",
    val dockBorderHex: String = "#334155",
    val drawerBackgroundHex: String = "#0F172A",
    val indicatorActiveHex: String = "#F8FAFC",
    val indicatorInactiveHex: String = "#64748B",
    val badgeSurfaceHex: String = "#1E293B",
)

@Serializable
enum class ThemeFontFamily {
    SYSTEM_SANS,
    ROUNDED,
    SERIF,
    MONOSPACE,
}

@Serializable
enum class ThemeFontWeight {
    NORMAL,
    MEDIUM,
    SEMIBOLD,
    BOLD,
}

@Serializable
data class ThemeTypography(
    val fontFamily: ThemeFontFamily = ThemeFontFamily.SYSTEM_SANS,
    val labelSizeSp: Float = 11.5f,
    val labelWeight: ThemeFontWeight = ThemeFontWeight.MEDIUM,
    val labelLetterSpacingSp: Float = 0.1f,
    val headerSizeSp: Float = 18f,
)

@Serializable
enum class IconShapeStyle {
    CIRCLE,
    SQUIRCLE,
    ROUNDED_SQUARE,
    TEARDROP,
    SQUARE,
    // 20 custom vector masks (paths-100x100/shapes.json)
    AURELIA_SQUIRCLE,
    ZIGGURAT_STEP,
    HOPLITE_SHIELD,
    YGGDRASIL_LEAF,
    TORII_CREST,
    TIDAL_TILE,
    KEYHOLE_RELIQUARY,
    OPEN_TOME,
    ECLIPSE_QUATREFOIL,
    COMET_STAR,
    LOTUS_OCTAVE,
    HELIX_SKEW,
    SYNAPSE_GEAR,
    CRYSTAL_HEX,
    CIRCUIT_CORNER,
    MOON_BITE,
    ORBIT_DIAMOND,
    DREAM_ARCH,
    MUSE_PALETTE,
    CHROMA_MASK;

    val displayLabel: String
        get() = name.lowercase().split("_").joinToString(" ") { part ->
            part.replaceFirstChar { it.uppercase() }
        }
}

@Serializable
enum class IconTintMode {
    ORIGINAL,
    MONOCHROME_TINT,
    PASTEL_WASH,
    SUBTLE_DESATURATE,
}

@Serializable
data class ThemeIcons(
    val shape: IconShapeStyle = IconShapeStyle.SQUIRCLE,
    val sizeDp: Float = 54f,
    val tintMode: IconTintMode = IconTintMode.ORIGINAL,
    val tintColorHex: String = "#E2E8F0",
    val tintAlpha: Float = 0.0f,
    val containerBackgroundHex: String = "#1E293B",
    val containerBackgroundAlpha: Float = 0.18f,
    val borderWidthDp: Float = 0f,
    val borderColorHex: String = "#475569",
    val themedIcons: Boolean = false,
)

@Serializable
data class ThemeLabels(
    val showHomeLabels: Boolean = true,
    val showDrawerLabels: Boolean = true,
    val maxLines: Int = 1,
    val shadowEnabled: Boolean = true,
    val uppercase: Boolean = false,
)

@Serializable
enum class DockStyle {
    FLOATING_PILL,
    FULL_BAR,
    TRANSPARENT,
    BORDERED_CARD,
}

@Serializable
data class ThemeDock(
    val style: DockStyle = DockStyle.FLOATING_PILL,
    val cornerRadiusDp: Float = 28f,
    val horizontalMarginDp: Float = 16f,
    val verticalPaddingDp: Float = 12f,
    val opacity: Float = 0.72f,
    val showLabels: Boolean = false,
    val borderWidthDp: Float = 1f,
)

@Serializable
data class ThemeGrid(
    val columns: Int = 4,
    val rows: Int = 5,
    val horizontalSpacingDp: Float = 10f,
    val verticalSpacingDp: Float = 14f,
    val pageHorizontalPaddingDp: Float = 18f,
    val pageTopPaddingDp: Float = 12f,
    val pageBottomPaddingDp: Float = 12f,
    val dockIconCount: Int = 4,
)

@Serializable
data class ThemeWallpaper(
    val useSystemWallpaper: Boolean = true,
    val tintColorHex: String = "#0B1020",
    val tintAlpha: Float = 0.42f,
    val homeBlurRadiusDp: Float = 0f,
    val drawerBlurRadiusDp: Float = 18f,
    val recommendedWallpaperId: String? = null,
)

@Serializable
enum class PageIndicatorStyle {
    DOTS,
    BAR,
    NUMBERS,
    HIDDEN,
}

@Serializable
data class ThemePageLayout(
    val indicatorStyle: PageIndicatorStyle = PageIndicatorStyle.DOTS,
    val showHeaderClock: Boolean = true,
    val pageCardCornerRadiusDp: Float = 28f,
    val pageCardBackgroundAlpha: Float = 0.0f,
)

@Serializable
enum class SearchBarStyle {
    PILL,
    ROUNDED,
    OUTLINED,
    MINIMAL,
    HIDDEN,
}

@Serializable
data class ThemeSearchBar(
    val style: SearchBarStyle = SearchBarStyle.PILL,
    val showOnPage1: Boolean = true,
    val cornerRadiusDp: Float = 24f,
    val backgroundOpacity: Float = 0.78f,
    val borderWidthDp: Float = 1f,
)
