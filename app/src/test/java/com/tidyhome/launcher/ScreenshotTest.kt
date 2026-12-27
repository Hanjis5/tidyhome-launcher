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
import com.tidyhome.launcher.model.WidgetPlacement
import com.tidyhome.launcher.ui.screens.AppDrawerSheet
import com.tidyhome.launcher.ui.screens.HomeScreen
import com.tidyhome.launcher.ui.screens.ThemeGalleryScreen
import com.tidyhome.launcher.ui.theme.TidyHomeTheme
import org.junit.Rule
import org.junit.Test

/**
 * Renders real Jetpack Compose UI screenshots on the JVM via Paparazzi (layoutlib)
 * for Home, Pinned Favorites + Widget, 4 new bundled themes, App Drawer, and Theme Gallery.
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

    private fun pinnedAndWidgetLayout(): LauncherLayoutState {
        var layout = LayoutOrganizer.sortAndCompact(messyLayout(), sampleApps, grid, keepDockSeparate = true).state
        // Pin 3 non-alphabetical favorites to top of page 1: YouTube, Spotify, Notes
        val youtube = sampleApps.first { it.label == "YouTube" }
        val spotify = sampleApps.first { it.label == "Spotify" }
        val notes = sampleApps.first { it.label == "Notes" }
        layout = LayoutOrganizer.togglePinToPage1(layout, youtube, sampleApps, grid, keepDockSeparate = true).first
        layout = LayoutOrganizer.togglePinToPage1(layout, spotify, sampleApps, grid, keepDockSeparate = true).first
        layout = LayoutOrganizer.togglePinToPage1(layout, notes, sampleApps, grid, keepDockSeparate = true).first

        val widget = WidgetPlacement(
            appWidgetId = 101,
            packageName = "com.google.android.apps.weather",
            providerClass = "WeatherWidget",
            label = "Weather & Forecast",
            page = 0,
            row = 3,
            col = 0,
            colSpan = 4,
            rowSpan = 2,
        )
        return LayoutOrganizer.addWidget(layout, sampleApps, widget, grid, keepDockSeparate = true)
    }

    private fun renderHome(theme: com.tidyhome.launcher.model.LauncherTheme, layout: LauncherLayoutState) {
        val solidTheme = theme.copy(wallpaper = theme.wallpaper.copy(useSystemWallpaper = false))
        paparazzi.snapshot {
            TidyHomeTheme(solidTheme) {
                HomeScreen(
                    theme = solidTheme,
                    layout = layout,
                    grid = grid,
                    appsByKey = appsByKey,
                    isDefaultLauncher = true,
                    showDefaultBanner = false,
                    showActionBar = true,
                    gapCount = LayoutOrganizer.countEmptyGaps(layout.placements, grid, layout.totalPages, layout.widgets),
                    onAppClick = {},
                    onAppLongClick = {},
                    onOpenDrawer = {},
                    onSortAndCompact = {},
                    onOpenThemes = {},
                    onOpenSettings = {},
                    onRequestDefaultLauncher = {},
                    onDismissDefaultBanner = {},
                    clockTextOverride = "3:14",
                    dateTextOverride = "Sat, Dec 26",
                )
            }
        }
    }

    @Test
    fun home_before_sort_and_compact() {
        renderHome(BundledThemes.obsidianDark, messyLayout())
    }

    @Test
    fun home_after_sort_and_compact() {
        val compacted = LayoutOrganizer.sortAndCompact(messyLayout(), sampleApps, grid, keepDockSeparate = true).state
        renderHome(BundledThemes.obsidianDark, compacted)
    }

    @Test
    fun home_pinned_favorites_and_widget() {
        renderHome(BundledThemes.obsidianDark, pinnedAndWidgetLayout())
    }

    @Test
    fun theme_sunset_glow() {
        val compacted = LayoutOrganizer.sortAndCompact(messyLayout(), sampleApps, grid, keepDockSeparate = true).state
        renderHome(BundledThemes.sunsetGlow, compacted)
    }

    @Test
    fun theme_deep_forest() {
        val compacted = LayoutOrganizer.sortAndCompact(messyLayout(), sampleApps, grid, keepDockSeparate = true).state
        renderHome(BundledThemes.deepForest, compacted)
    }

    @Test
    fun theme_retro_pixel() {
        val compacted = LayoutOrganizer.sortAndCompact(messyLayout(), sampleApps, grid, keepDockSeparate = true).state
        renderHome(BundledThemes.retroPixel, compacted)
    }

    @Test
    fun theme_croissant_rover() {
        renderHome(BundledThemes.croissantRover, pinnedAndWidgetLayout())
    }

    @Test
    fun theme_croissant_rover_with_wallpaper() {
        val theme = BundledThemes.croissantRover
        val layout = pinnedAndWidgetLayout()
        paparazzi.snapshot {
            TidyHomeTheme(theme) {
                HomeScreen(
                    theme = theme,
                    layout = layout,
                    grid = grid,
                    appsByKey = appsByKey,
                    isDefaultLauncher = true,
                    showDefaultBanner = false,
                    showActionBar = true,
                    gapCount = 0,
                    selectedBundledWallpaperId = "wp_croissant_rover",
                    allAppsForSearch = LayoutOrganizer.sortAppsAlphabetically(sampleApps),
                    onAppClick = {},
                    onAppLongClick = {},
                    onOpenDrawer = {},
                    onSortAndCompact = {},
                    onOpenThemes = {},
                    onOpenSettings = {},
                    onRequestDefaultLauncher = {},
                    onDismissDefaultBanner = {},
                    clockTextOverride = "3:40",
                    dateTextOverride = "Sat, Dec 26",
                )
            }
        }
    }

    @Test
    fun home_search_cal() {
        val theme = BundledThemes.croissantRover
        val layout = pinnedAndWidgetLayout()
        paparazzi.snapshot {
            TidyHomeTheme(theme) {
                HomeScreen(
                    theme = theme,
                    layout = layout,
                    grid = grid,
                    appsByKey = appsByKey,
                    isDefaultLauncher = true,
                    showDefaultBanner = false,
                    showActionBar = true,
                    gapCount = 0,
                    selectedBundledWallpaperId = "wp_croissant_rover",
                    allAppsForSearch = LayoutOrganizer.sortAppsAlphabetically(sampleApps),
                    initialSearchQuery = "cal",
                    onAppClick = {},
                    onAppLongClick = {},
                    onOpenDrawer = {},
                    onSortAndCompact = {},
                    onOpenThemes = {},
                    onOpenSettings = {},
                    onRequestDefaultLauncher = {},
                    onDismissDefaultBanner = {},
                    clockTextOverride = "3:40",
                    dateTextOverride = "Sat, Dec 26",
                )
            }
        }
    }

    @Test
    fun home_search_web_fallback() {
        val theme = BundledThemes.croissantRover
        val layout = pinnedAndWidgetLayout()
        paparazzi.snapshot {
            TidyHomeTheme(theme) {
                HomeScreen(
                    theme = theme,
                    layout = layout,
                    grid = grid,
                    appsByKey = appsByKey,
                    isDefaultLauncher = true,
                    showDefaultBanner = false,
                    showActionBar = true,
                    gapCount = 0,
                    selectedBundledWallpaperId = "wp_croissant_rover",
                    allAppsForSearch = LayoutOrganizer.sortAppsAlphabetically(sampleApps),
                    initialSearchQuery = "croissant recipes",
                    onAppClick = {},
                    onAppLongClick = {},
                    onOpenDrawer = {},
                    onSortAndCompact = {},
                    onOpenThemes = {},
                    onOpenSettings = {},
                    onRequestDefaultLauncher = {},
                    onDismissDefaultBanner = {},
                    clockTextOverride = "5:43",
                    dateTextOverride = "Sat, Dec 26",
                )
            }
        }
    }

    @Test
    fun theme_high_contrast() {
        val compacted = LayoutOrganizer.sortAndCompact(messyLayout(), sampleApps, grid, keepDockSeparate = true).state
        renderHome(BundledThemes.highContrast, compacted)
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

    @Test
    fun backgrounds_gallery() {
        val theme = BundledThemes.croissantRover
        paparazzi.snapshot {
            TidyHomeTheme(theme) {
                ThemeGalleryScreen(
                    activeTheme = theme,
                    allThemes = BundledThemes.all,
                    bundledIds = BundledThemes.all.map { it.id }.toSet(),
                    sampleApps = LayoutOrganizer.sortAppsAlphabetically(sampleApps),
                    selectedBundledWallpaperId = "wp_croissant_rover",
                    onApplyTheme = {},
                    onExportTheme = {},
                    onImportThemeClick = {},
                    onDeleteCustomTheme = {},
                    onDismiss = {},
                    initialTab = 1,
                )
            }
        }
    }

    @Test
    fun phase2_autofolders_context_and_rover() {
        val theme = BundledThemes.croissantRover
        val base = pinnedAndWidgetLayout().copy(widgets = emptyList())
        val foldered = LayoutOrganizer.autoFolderByCategory(base, sampleApps, grid, keepDockSeparate = true)
        val contextApps = listOf(
            sampleApps.first { it.label == "Spotify" },
            sampleApps.first { it.label == "YouTube" },
            sampleApps.first { it.label == "Maps" },
            sampleApps.first { it.label == "Notes" },
        )
        paparazzi.snapshot {
            TidyHomeTheme(theme) {
                HomeScreen(
                    theme = theme,
                    layout = foldered,
                    grid = grid,
                    appsByKey = appsByKey,
                    isDefaultLauncher = true,
                    showDefaultBanner = false,
                    showActionBar = true,
                    gapCount = 0,
                    selectedBundledWallpaperId = "wp_croissant_rover",
                    allAppsForSearch = LayoutOrganizer.sortAppsAlphabetically(sampleApps),
                    activeContextLabel = com.tidyhome.launcher.model.DayContext.EVENING,
                    contextApps = contextApps,
                    showCroissantRover = true,
                    isScreenActive = true,
                    onAppClick = {},
                    onAppLongClick = {},
                    onOpenDrawer = {},
                    onSortAndCompact = {},
                    onOpenThemes = {},
                    onOpenSettings = {},
                    onRequestDefaultLauncher = {},
                    onDismissDefaultBanner = {},
                    clockTextOverride = "6:15",
                    dateTextOverride = "Sat, Dec 26",
                )
            }
        }
    }

    @Test
    fun phase2_theme_creator() {
        val base = BundledThemes.croissantRover
        paparazzi.snapshot {
            TidyHomeTheme(base) {
                com.tidyhome.launcher.ui.screens.ThemeCreatorScreen(
                    baseTheme = base,
                    sampleApps = LayoutOrganizer.sortAppsAlphabetically(sampleApps),
                    onSaveTheme = {},
                    onExportTheme = {},
                    onDismiss = {},
                )
            }
        }
    }

    private fun renderThemeWithWallpaper(theme: com.tidyhome.launcher.model.LauncherTheme) {
        val compacted = LayoutOrganizer.sortAndCompact(messyLayout(), sampleApps, grid, keepDockSeparate = true).state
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
                    selectedBundledWallpaperId = theme.wallpaper.recommendedWallpaperId,
                    allAppsForSearch = LayoutOrganizer.sortAppsAlphabetically(sampleApps),
                    onAppClick = {},
                    onAppLongClick = {},
                    onOpenDrawer = {},
                    onSortAndCompact = {},
                    onOpenThemes = {},
                    onOpenSettings = {},
                    onRequestDefaultLauncher = {},
                    onDismissDefaultBanner = {},
                    clockTextOverride = "5:20",
                    dateTextOverride = "Sat, Dec 26",
                )
            }
        }
    }

    @Test fun pack_material_you() = renderThemeWithWallpaper(BundledThemes.materialYouFallback)
    @Test fun pack_nothing_matrix() = renderThemeWithWallpaper(BundledThemes.nothingMatrix)
    @Test fun pack_amoled_neon() = renderThemeWithWallpaper(BundledThemes.amoledNeon)
    @Test fun pack_pastel_kawaii() = renderThemeWithWallpaper(BundledThemes.pastelKawaii)
    @Test fun pack_medieval() = renderThemeWithWallpaper(BundledThemes.medieval)
    @Test fun pack_apocalypse() = renderThemeWithWallpaper(BundledThemes.apocalypse)
    @Test fun pack_hacking() = renderThemeWithWallpaper(BundledThemes.hacking)
    @Test fun pack_anime_sky() = renderThemeWithWallpaper(BundledThemes.animeSky)
    @Test fun pack_myths() = renderThemeWithWallpaper(BundledThemes.myths)
    @Test fun pack_horror() = renderThemeWithWallpaper(BundledThemes.horror)

    @Test
    fun v054_custom_clock_and_sort_pill() {
        val theme = BundledThemes.croissantRover
        val compacted = LayoutOrganizer.sortAndCompact(messyLayout(), sampleApps, grid, keepDockSeparate = true).state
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
                    selectedBundledWallpaperId = theme.wallpaper.recommendedWallpaperId,
                    allAppsForSearch = LayoutOrganizer.sortAppsAlphabetically(sampleApps),
                    clockConfig = com.tidyhome.launcher.model.ClockConfig(
                        showClock = true,
                        showDate = true,
                        use24Hour = true,
                        showSeconds = true,
                        dateFormat = com.tidyhome.launcher.model.DateFormatStyle.FULL,
                        size = com.tidyhome.launcher.model.ClockSize.LARGE,
                        alignment = com.tidyhome.launcher.model.ClockAlignment.CENTER,
                    ),
                    sortMode = com.tidyhome.launcher.model.SortMode.SIZE,
                    onAppClick = {},
                    onAppLongClick = {},
                    onOpenDrawer = {},
                    onSortAndCompact = {},
                    onOpenThemes = {},
                    onOpenSettings = {},
                    onRequestDefaultLauncher = {},
                    onDismissDefaultBanner = {},
                    clockTextOverride = "17:42:08",
                    dateTextOverride = "Saturday, December 26",
                )
            }
        }
    }

    @Test
    fun v070_local_panel() {
        val theme = BundledThemes.croissantRover
        val base = LayoutOrganizer.sortAndCompact(messyLayout(), sampleApps, grid, keepDockSeparate = true).state
        val withFolders = base.copy(
            folders = listOf(
                com.tidyhome.launcher.model.HomeFolder(
                    id = "f-prod",
                    name = "Productivity",
                    memberComponentKeys = sampleApps.take(3).map { it.componentKey },
                    page = 0,
                    row = 0,
                    col = 0,
                ),
                com.tidyhome.launcher.model.HomeFolder(
                    id = "f-media",
                    name = "Media",
                    memberComponentKeys = sampleApps.drop(3).take(2).map { it.componentKey },
                    page = 0,
                    row = 0,
                    col = 1,
                ),
            ),
        )
        val now = 1_798_340_000_000L
        paparazzi.snapshot {
            TidyHomeTheme(theme) {
                HomeScreen(
                    theme = theme,
                    layout = withFolders,
                    grid = grid,
                    appsByKey = appsByKey,
                    isDefaultLauncher = true,
                    showDefaultBanner = false,
                    showActionBar = true,
                    gapCount = 0,
                    initialPage = -1,
                    selectedBundledWallpaperId = theme.wallpaper.recommendedWallpaperId,
                    allAppsForSearch = LayoutOrganizer.sortAppsAlphabetically(sampleApps),
                    leftPanelConfig = com.tidyhome.launcher.model.LeftPanelConfig(
                        mode = com.tidyhome.launcher.model.LeftPanelMode.LOCAL_PANEL,
                    ),
                    hasCalendarPermission = true,
                    todayEvents = listOf(
                        com.tidyhome.launcher.data.AgendaEvent(1L, "Design Review", now + 3_600_000L, now + 5_400_000L, false),
                        com.tidyhome.launcher.data.AgendaEvent(2L, "Gym Session", now + 10_800_000L, now + 14_400_000L, false),
                    ),
                    batteryStorage = com.tidyhome.launcher.data.BatteryStorageStatus(
                        batteryPercent = 82,
                        isCharging = false,
                        freeStorageGb = 148.4f,
                        totalStorageGb = 256f,
                    ),
                    recentlyInstalledApps = sampleApps.take(4),
                    localNoteText = "Buy coffee beans\nTest v0.7.0 on Pixel",
                    onAppClick = {},
                    onAppLongClick = {},
                    onOpenDrawer = {},
                    onSortAndCompact = {},
                    onOpenThemes = {},
                    onOpenSettings = {},
                    onRequestDefaultLauncher = {},
                    onDismissDefaultBanner = {},
                    clockTextOverride = "8:40",
                    dateTextOverride = "Sat, Dec 26",
                )
            }
        }
    }

    @Test
    fun v059_custom_icon_mask_muse_palette() {
        val base = BundledThemes.myths
        val theme = base.copy(icons = base.icons.copy(shape = com.tidyhome.launcher.model.IconShapeStyle.MUSE_PALETTE))
        renderThemeWithWallpaper(theme)
    }

    @Test
    fun v059_custom_icon_mask_hoplite_shield() {
        val base = BundledThemes.croissantRover
        val theme = base.copy(icons = base.icons.copy(shape = com.tidyhome.launcher.model.IconShapeStyle.HOPLITE_SHIELD))
        renderThemeWithWallpaper(theme)
    }

    @Test
    fun v071_cohesion_croissant_rover_themed_icons() {
        val base = BundledThemes.croissantRover
        val theme = base.copy(icons = base.icons.copy(themedIcons = true))
        renderThemeWithWallpaper(theme)
    }

    @Test
    fun v071_cohesion_horror_themed_icons() {
        val base = BundledThemes.horror
        val theme = base.copy(icons = base.icons.copy(themedIcons = true))
        renderThemeWithWallpaper(theme)
    }

    @Test
    fun v073_system_colors_hint_card() {
        val base = BundledThemes.horror
        val theme = base.copy(icons = base.icons.copy(themedIcons = true))
        val compacted = LayoutOrganizer.sortAndCompact(messyLayout(), sampleApps, grid, keepDockSeparate = true).state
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
                    selectedBundledWallpaperId = theme.wallpaper.recommendedWallpaperId,
                    allAppsForSearch = LayoutOrganizer.sortAppsAlphabetically(sampleApps),
                    showSystemColorsHint = true,
                    onAppClick = {},
                    onAppLongClick = {},
                    onOpenDrawer = {},
                    onSortAndCompact = {},
                    onOpenThemes = {},
                    onOpenSettings = {},
                    onRequestDefaultLauncher = {},
                    onDismissDefaultBanner = {},
                    clockTextOverride = "9:37",
                    dateTextOverride = "Sat, Dec 26",
                )
            }
        }
    }
}
