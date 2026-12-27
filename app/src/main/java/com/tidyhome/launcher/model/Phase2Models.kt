package com.tidyhome.launcher.model

import kotlinx.serialization.Serializable

/**
 * A folder placed on a home screen page occupying a single grid cell.
 * Sort & Compact treats each folder as one cell while pinned favorites remain exempt.
 */
@Serializable
data class HomeFolder(
    val id: String,
    val name: String,
    val category: String? = null,
    val memberComponentKeys: List<String> = emptyList(),
    val page: Int = 0,
    val row: Int = 0,
    val col: Int = 0,
)

/**
 * Time-of-day context buckets driven strictly by device clock (no location, no tracking).
 */
@Serializable
enum class DayContext(val label: String, val defaultStartHour: Int) {
    MORNING("Morning", 5),
    WORKDAY("Workday", 9),
    EVENING("Evening", 17),
    NIGHT("Night", 21),
}

@Serializable
data class ContextConfig(
    val enabled: Boolean = false,
    val morningStartHour: Int = 5,
    val workdayStartHour: Int = 9,
    val eveningStartHour: Int = 17,
    val nightStartHour: Int = 21,
    /** Manual override; null means follow the device clock automatically. */
    val manualOverride: DayContext? = null,
    val appsByContext: Map<String, List<String>> = emptyMap(),
) {
    fun activeContext(currentHour24: Int): DayContext {
        manualOverride?.let { return it }
        val h = ((currentHour24 % 24) + 24) % 24
        val sorted = listOf(
            DayContext.MORNING to morningStartHour.coerceIn(0, 23),
            DayContext.WORKDAY to workdayStartHour.coerceIn(0, 23),
            DayContext.EVENING to eveningStartHour.coerceIn(0, 23),
            DayContext.NIGHT to nightStartHour.coerceIn(0, 23),
        ).sortedBy { it.second }

        var chosen = sorted.last().first
        for ((ctx, start) in sorted) {
            if (h >= start) chosen = ctx
        }
        return chosen
    }
}

/**
 * Individually toggleable home gestures (none enabled to conflict with scrolling/swiping).
 */
@Serializable
data class GestureSettings(
    val doubleTapToLock: Boolean = false,
    val swipeDownNotifications: Boolean = false,
    val swipeUpAppShortcuts: Boolean = false,
)

/**
 * Single portable backup file containing pages, dock, pins, folders, widgets,
 * active theme, custom themes, and settings (local SAF only — no cloud/account).
 */
@Serializable
data class LauncherBackupBundle(
    val backupVersion: Int = CURRENT_BACKUP_VERSION,
    val exportedAtEpochMs: Long = 0L,
    val layout: LauncherLayoutState,
    val settings: LauncherSettings,
    val activeThemeSnapshot: LauncherTheme,
    val customThemes: List<LauncherTheme> = emptyList(),
) {
    companion object {
        const val CURRENT_BACKUP_VERSION = 1
        const val FILE_EXTENSION = ".tidybackup.json"
    }
}

@Serializable
enum class SortMode(val shortLabel: String, val displayLabel: String) {
    ALPHABETICAL("A–Z", "Alphabetical (A–Z)"),
    INSTALL_DATE("Date", "Install date (newest)"),
    SIZE("Size", "App size (largest)"),
}

@Serializable
enum class DateFormatStyle(val pattern: String, val label: String) {
    SHORT("EEE, MMM d", "Short"),
    FULL("EEEE, MMMM d", "Full"),
    NUMERIC("M/d/yyyy", "Numeric"),
    DAY_MONTH("MMM d", "Day/Mo"),
}

@Serializable
enum class ClockSize(val scaleFactor: Float, val label: String) {
    SMALL(1.12f, "Small"),
    MEDIUM(1.45f, "Medium"),
    LARGE(1.90f, "Large"),
}

@Serializable
enum class ClockAlignment(val label: String) {
    LEFT("Left"),
    CENTER("Center"),
    RIGHT("Right"),
}

@Serializable
data class ClockConfig(
    val showClock: Boolean = true,
    val showDate: Boolean = true,
    val use24Hour: Boolean = false,
    val showSeconds: Boolean = false,
    val dateFormat: DateFormatStyle = DateFormatStyle.SHORT,
    val size: ClockSize = ClockSize.MEDIUM,
    val alignment: ClockAlignment = ClockAlignment.LEFT,
)

@Serializable
enum class LeftPanelMode(val label: String) {
    OFF("Off"),
    LOCAL_PANEL("Local hub"),
    OPEN_APP("Open app"),
}

@Serializable
data class LeftPanelConfig(
    val mode: LeftPanelMode = LeftPanelMode.LOCAL_PANEL,
    val appPackageName: String? = null,
    val appLabel: String? = null,
) {
    companion object {
        const val LEFT_PANEL_PAGE = -1
    }
}
