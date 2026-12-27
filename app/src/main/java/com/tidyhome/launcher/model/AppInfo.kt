package com.tidyhome.launcher.model

import android.graphics.Bitmap
import kotlinx.serialization.Serializable

/**
 * Runtime representation of a launchable installed app.
 * Icons are kept in memory / cached separately so persisted state stays tiny and fast.
 */
data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: Bitmap? = null,
    val monochromeIcon: Bitmap? = null,
    val accentColorArgb: Int = 0xFF6366F1.toInt(),
    val installTimeMs: Long = 0L,
    val sizeBytes: Long = 0L,
) {
    val componentKey: String
        get() = "$packageName/$activityName"
}

/**
 * A single icon placed on a home screen page at a specific grid slot.
 */
@Serializable
data class HomePlacement(
    val componentKey: String,
    val packageName: String,
    val activityName: String,
    val label: String,
    val page: Int,
    val row: Int,
    val col: Int,
    val isPinned: Boolean = false,
)

/**
 * A single icon pinned to the dock.
 */
@Serializable
data class DockItem(
    val componentKey: String,
    val packageName: String,
    val activityName: String,
    val label: String,
    val slot: Int,
)

/**
 * A hosted Android AppWidget placed on a home screen page.
 * Cells covered by [row, row+rowSpan) x [col, col+colSpan) stay reserved across Sort & Compact.
 */
@Serializable
data class WidgetPlacement(
    val appWidgetId: Int,
    val packageName: String,
    val providerClass: String,
    val label: String,
    val page: Int,
    val row: Int,
    val col: Int,
    val colSpan: Int = 2,
    val rowSpan: Int = 2,
)

/**
 * Persisted launcher layout across restarts and reboots.
 */
@Serializable
data class LauncherLayoutState(
    val placements: List<HomePlacement> = emptyList(),
    val dockItems: List<DockItem> = emptyList(),
    val pinnedHomeKeys: List<String> = emptyList(),
    val folders: List<HomeFolder> = emptyList(),
    val widgets: List<WidgetPlacement> = emptyList(),
    val totalPages: Int = 1,
    val lastCompactedEpochMs: Long = 0L,
)

/**
 * User-configurable launcher preferences (independent of or overriding theme defaults).
 */
@Serializable
data class LauncherSettings(
    val activeThemeId: String = "obsidian-dark",
    val gridColumnsOverride: Int? = null,
    val gridRowsOverride: Int? = null,
    val dockIconCountOverride: Int? = null,
    val autoCompactOnPackageChange: Boolean = true,
    val keepDockSeparateFromHome: Boolean = true,
    val showHomeActionBar: Boolean = true,
    val showMostUsedRow: Boolean = false,
    val selectedBundledWallpaperId: String? = null,
    val contextConfig: ContextConfig = ContextConfig(),
    val gestures: GestureSettings = GestureSettings(),
    val croissantRoverLiveBgEnabled: Boolean = false,
    val sortMode: SortMode = SortMode.ALPHABETICAL,
    val clockConfig: ClockConfig = ClockConfig(),
    val leftPanelConfig: LeftPanelConfig = LeftPanelConfig(),
    val localNoteText: String = "",
    val iconShapeOverride: IconShapeStyle? = null,
    val themedIconsOverride: Boolean? = null,
    val defaultLauncherBannerDismissed: Boolean = false,
)
