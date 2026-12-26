package com.tidyhome.launcher

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.tidyhome.launcher.data.BundledThemes
import com.tidyhome.launcher.domain.GridDimensions
import com.tidyhome.launcher.domain.LayoutOrganizer
import com.tidyhome.launcher.model.AppInfo
import com.tidyhome.launcher.model.DockItem
import com.tidyhome.launcher.model.HomePlacement
import com.tidyhome.launcher.model.LauncherLayoutState
import com.tidyhome.launcher.ui.screens.AppDrawerSheet
import com.tidyhome.launcher.ui.screens.HomeScreen
import com.tidyhome.launcher.ui.screens.ThemeGalleryScreen
import com.tidyhome.launcher.ui.theme.TidyHomeTheme
import org.junit.Rule
import org.junit.Test

/**
 * Renders real Jetpack Compose UI screenshots on the JVM via Paparazzi (layoutlib)
 * for Home, App Drawer, Theme Gallery, and Before/After Sort & Compact.
 */
class ScreenshotTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_6,
        theme = "android:Theme.Material.NoActionBar",
        showSystemUi = false,
    )

    private val sampleApps = listOf(
        AppInfo("com.google.android.apps.maps", "Main", "Maps", accentColorArgb = 0xFF10B981.toInt()),
        AppInfo("com.spotify.music", "Main", "Spotify", accentColorArgb = 0xFF22C55E.toInt()),
        AppInfo("com.google.android.calendar", "Main", "Calendar", accentColorArgb = 0xFF3B82F6.toInt()),
        AppInfo("com.google.android.calculator", "Main", "Calculator", accentColorArgb = 0xFF6366F1.toInt()),
        AppInfo("com.android.settings", "Main", "Settings", accentColorArgb = 0xFF64748B.toInt()),
        AppInfo("com.google.android.deskclock", "Main", "Clock", accentColorArgb = 0xFF0EA5E9.toInt()),
        AppInfo("com.google.android.keep", "Main", "Notes", accentColorArgb = 0xFFF59E0B.toInt()),
        AppInfo("com.google.android.apps.photos", "Main", "Photos", accentColorArgb = 0xFFEC4899.toInt()),
        AppInfo("com.google.android.gm", "Main", "Gmail", accentColorArgb = 0xFFEF4444.toInt()),
        AppInfo("com.google.android.youtube", "Main", "YouTube", accentColorArgb = 0xFFDC2626.toInt()),
        AppInfo("com.google.android.apps.docs", "Main", "Drive", accentColorArgb = 0xFF14B8A6.toInt()),
        AppInfo("com.google.android.apps.weather", "Main", "Weather", accentColorArgb = 0xFF38BDF8.toInt()),
        AppInfo("com.google.android.dialer", "Main", "Phone", accentColorArgb = 0xFF2563EB.toInt()),
        AppInfo("com.google.android.apps.messaging", "Main", "Messages", accentColorArgb = 0xFF06B6D4.toInt()),
        AppInfo("com.android.chrome", "Main", "Chrome", accentColorArgb = 0xFFF97316.toInt()),
        AppInfo("com.google.android.GoogleCamera", "Main", "Camera", accentColorArgb = 0xFF8B5CF6.toInt()),
    )

    private val dockItems = listOf(
        DockItem("com.google.android.dialer/Main", "com.google.android.dialer", "Main", "Phone", 0),
        DockItem("com.google.android.apps.messaging/Main", "com.google.android.apps.messaging", "Main", "Messages", 1),
        DockItem("com.android.chrome/Main", "com.android.chrome", "Main", "Chrome", 2),
        DockItem("com.google.android.GoogleCamera/Main", "com.google.android.GoogleCamera", "Main", "Camera", 3),
    )

    private val grid = GridDimensions(columns = 4, rows = 5, dockCount = 4)
    private val appsByKey = sampleApps.associateBy { it.componentKey }
    private val homeAppsOnly = sampleApps.filterNot { app -> dockItems.any { it.componentKey == app.componentKey } }

    private fun messyLayout(): LauncherLayoutState {
        // Deliberately unsorted with 8 empty gaps across 2 pages
        val placements = listOf(
            HomePlacement(homeAppsOnly[0].componentKey, homeAppsOnly[0].packageName, "Main", homeAppsOnly[0].label, 0, 0, 0),
            HomePlacement(homeAppsOnly[1].componentKey, homeAppsOnly[1].packageName, "Main", homeAppsOnly[1].label, 0, 0, 2),
            HomePlacement(homeAppsOnly[2].componentKey, homeAppsOnly[2].packageName, "Main", homeAppsOnly[2].label, 0, 1, 1),
            HomePlacement(homeAppsOnly[3].componentKey, homeAppsOnly[3].packageName, "Main", homeAppsOnly[3].label, 0, 1, 3),
            HomePlacement(homeAppsOnly[4].componentKey, homeAppsOnly[4].packageName, "Main", homeAppsOnly[4].label, 0, 2, 0),
            HomePlacement(homeAppsOnly[5].componentKey, homeAppsOnly[5].packageName, "Main", homeAppsOnly[5].label, 0, 3, 2),
            HomePlacement(homeAppsOnly[6].componentKey, homeAppsOnly[6].packageName, "Main", homeAppsOnly[6].label, 0, 3, 3),
            HomePlacement(homeAppsOnly[7].componentKey, homeAppsOnly[7].packageName, "Main", homeAppsOnly[7].label, 0, 4, 1),
            HomePlacement(homeAppsOnly[8].componentKey, homeAppsOnly[8].packageName, "Main", homeAppsOnly[8].label, 1, 0, 0),
            HomePlacement(homeAppsOnly[9].componentKey, homeAppsOnly[9].packageName, "Main", homeAppsOnly[9].label, 1, 1, 2),
            HomePlacement(homeAppsOnly[10].componentKey, homeAppsOnly[10].packageName, "Main", homeAppsOnly[10].label, 1, 2, 0),
            HomePlacement(homeAppsOnly[11].componentKey, homeAppsOnly[11].packageName, "Main", homeAppsOnly[11].label, 1, 3, 3),
        )
        return LauncherLayoutState(placements = placements, dockItems = dockItems, totalPages = 2)
    }

    @Test
    fun home_before_sort_and_compact() {
        val messy = messyLayout()
        val theme = BundledThemes.obsidianDark.copy(
            wallpaper = BundledThemes.obsidianDark.wallpaper.copy(useSystemWallpaper = false),
        )
        paparazzi.snapshot {
            TidyHomeTheme(theme) {
                HomeScreen(
                    theme = theme,
                    layout = messy,
                    grid = grid,
                    appsByKey = appsByKey,
                    isDefaultLauncher = true,
                    showDefaultBanner = false,
                    showActionBar = true,
                    gapCount = LayoutOrganizer.countEmptyGaps(messy.placements, grid, messy.totalPages),
                    onAppClick = {},
                    onAppLongClick = {},
                    onOpenDrawer = {},
                    onSortAndCompact = {},
                    onOpenThemes = {},
                    onOpenSettings = {},
                    onRequestDefaultLauncher = {},
                    onDismissDefaultBanner = {},
                    clockTextOverride = "1:49",
                    dateTextOverride = "Sat, Dec 26",
                )
            }
        }
    }

    @Test
    fun home_after_sort_and_compact() {
        val compacted = LayoutOrganizer.sortAndCompact(
            current = messyLayout(),
            installedApps = sampleApps,
            grid = grid,
            keepDockSeparate = true,
        ).state
        val theme = BundledThemes.obsidianDark.copy(
            wallpaper = BundledThemes.obsidianDark.wallpaper.copy(useSystemWallpaper = false),
        )
        paparazzi.snapshot {
            TidyHomeTheme(theme) {
                HomeScreen(
                    theme = theme,
                    layout = compacted,
                    grid = grid,
                    appsByKey = appsByKey,
                    isDefaultLauncher = true,
                    showDefaultBanner = false,
                    showActionBar = true,
                    gapCount = 0,
                    onAppClick = {},
                    onAppLongClick = {},
                    onOpenDrawer = {},
                    onSortAndCompact = {},
                    onOpenThemes = {},
                    onOpenSettings = {},
                    onRequestDefaultLauncher = {},
                    onDismissDefaultBanner = {},
                    clockTextOverride = "1:49",
                    dateTextOverride = "Sat, Dec 26",
                )
            }
        }
    }

    @Test
    fun home_chroma_pop_theme() {
        val compacted = LayoutOrganizer.sortAndCompact(
            current = messyLayout(),
            installedApps = sampleApps,
            grid = grid,
            keepDockSeparate = true,
        ).state
        val theme = BundledThemes.chromaPop
        paparazzi.snapshot {
            TidyHomeTheme(theme) {
                HomeScreen(
                    theme = theme,
                    layout = compacted,
                    grid = grid,
                    appsByKey = appsByKey,
                    isDefaultLauncher = true,
                    showDefaultBanner = false,
                    showActionBar = true,
                    gapCount = 0,
                    onAppClick = {},
                    onAppLongClick = {},
                    onOpenDrawer = {},
                    onSortAndCompact = {},
                    onOpenThemes = {},
                    onOpenSettings = {},
                    onRequestDefaultLauncher = {},
                    onDismissDefaultBanner = {},
                    clockTextOverride = "1:49",
                    dateTextOverride = "Sat, Dec 26",
                )
            }
        }
    }

    @Test
    fun app_drawer_obsidian() {
        val theme = BundledThemes.obsidianDark
        paparazzi.snapshot {
            TidyHomeTheme(theme) {
                AppDrawerSheet(
                    theme = theme,
                    sortedApps = LayoutOrganizer.sortAppsAlphabetically(sampleApps),
                    grid = grid,
                    onAppClick = {},
                    onAppLongClick = {},
                    onDismiss = {},
                )
            }
        }
    }

    @Test
    fun theme_gallery() {
        val theme = BundledThemes.obsidianDark
        paparazzi.snapshot {
            TidyHomeTheme(theme) {
                ThemeGalleryScreen(
                    activeTheme = theme,
                    allThemes = BundledThemes.all,
                    bundledIds = BundledThemes.all.map { it.id }.toSet(),
                    sampleApps = LayoutOrganizer.sortAppsAlphabetically(sampleApps),
                    onApplyTheme = {},
                    onExportTheme = {},
                    onImportThemeClick = {},
                    onDeleteCustomTheme = {},
                    onDismiss = {},
                )
            }
        }
    }
}
