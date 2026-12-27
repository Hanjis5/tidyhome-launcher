package com.tidyhome.launcher

import com.tidyhome.launcher.domain.GridDimensions
import com.tidyhome.launcher.domain.LayoutOrganizer
import com.tidyhome.launcher.model.AppInfo
import com.tidyhome.launcher.model.DockItem
import com.tidyhome.launcher.model.HomePlacement
import com.tidyhome.launcher.model.LauncherLayoutState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LayoutOrganizerTest {

    private val grid4x5 = GridDimensions(columns = 4, rows = 5, dockCount = 4)

    private fun app(pkg: String, label: String) = AppInfo(
        packageName = "com.example.$pkg",
        activityName = "MainActivity",
        label = label,
    )

    @Test
    fun sortAndCompact_eliminatesGapsAndExtraPagesAndSortsAlphabetically() {
        val apps = listOf(
            app("zebra", "Zebra"),
            app("alpha", "Alpha"),
            app("mango", "Mango"),
            app("beta", "beta"),
            app("delta", "Delta"),
        )
        // Scattered across 3 pages with big gaps and one dead uninstalled app
        val messy = LauncherLayoutState(
            placements = listOf(
                HomePlacement("com.example.zebra/MainActivity", "com.example.zebra", "MainActivity", "Zebra", page = 0, row = 2, col = 3),
                HomePlacement("com.example.dead/MainActivity", "com.example.dead", "MainActivity", "DeadApp", page = 0, row = 0, col = 0),
                HomePlacement("com.example.alpha/MainActivity", "com.example.alpha", "MainActivity", "Alpha", page = 2, row = 4, col = 2),
                HomePlacement("com.example.mango/MainActivity", "com.example.mango", "MainActivity", "Mango", page = 1, row = 1, col = 1),
                HomePlacement("com.example.beta/MainActivity", "com.example.beta", "MainActivity", "beta", page = 0, row = 4, col = 0),
                HomePlacement("com.example.delta/MainActivity", "com.example.delta", "MainActivity", "Delta", page = 2, row = 0, col = 0),
            ),
            dockItems = emptyList(),
            totalPages = 3,
        )

        val result = LayoutOrganizer.sortAndCompact(
            current = messy,
            installedApps = apps,
            grid = grid4x5,
            keepDockSeparate = true,
            nowMs = 1000L,
        )

        assertEquals(1, result.removedDeadCount)
        assertTrue(result.emptyGapsClosed > 0)
        assertEquals(3, result.pagesBefore)
        assertEquals(1, result.pagesAfter)
        assertEquals(0, LayoutOrganizer.countEmptyGaps(result.state.placements, grid4x5, result.state.totalPages))
        assertEquals(
            listOf("Alpha", "beta", "Delta", "Mango", "Zebra"),
            result.state.placements.map { it.label },
        )
        assertEquals(0, result.state.placements[0].page)
        assertEquals(0, result.state.placements[0].row)
        assertEquals(0, result.state.placements[0].col)
        assertEquals(1, result.state.placements[4].row)
        assertEquals(0, result.state.placements[4].col)
    }

    @Test
    fun reconcile_removesUninstalledAppsAndAutoCompactsWhenEnabled() {
        val initialApps = listOf(
            app("phone", "Phone"),
            app("camera", "Camera"),
            app("music", "Music"),
            app("notes", "Notes"),
        )
        val initial = LayoutOrganizer.createInitialLayout(
            installedApps = initialApps,
            grid = GridDimensions(columns = 2, rows = 2, dockCount = 1),
            keepDockSeparate = true,
        )
        // Uninstall "Camera" and install "Calendar"
        val updatedApps = listOf(
            app("phone", "Phone"),
            app("music", "Music"),
            app("notes", "Notes"),
            app("calendar", "Calendar"),
        )

        val reconciled = LayoutOrganizer.reconcile(
            current = initial,
            installedApps = updatedApps,
            grid = GridDimensions(columns = 2, rows = 2, dockCount = 1),
            autoCompact = true,
            keepDockSeparate = true,
        )

        assertTrue(reconciled.placements.none { it.label == "Camera" })
        assertEquals(listOf("Calendar", "Music", "Notes"), reconciled.placements.map { it.label })
        assertEquals(0, LayoutOrganizer.countEmptyGaps(reconciled.placements, GridDimensions(2, 2, 1), reconciled.totalPages))
    }

    @Test
    fun reconcile_removesDeadDockItemsWithoutLeavingHomeDuplicates() {
        val apps = listOf(
            app("browser", "Browser"),
            app("maps", "Maps"),
        )
        val current = LauncherLayoutState(
            dockItems = listOf(
                DockItem("com.example.gone/MainActivity", "com.example.gone", "MainActivity", "Gone", slot = 0),
                DockItem("com.example.browser/MainActivity", "com.example.browser", "MainActivity", "Browser", slot = 1),
            ),
            placements = listOf(
                HomePlacement("com.example.maps/MainActivity", "com.example.maps", "MainActivity", "Maps", 0, 0, 0),
            ),
            totalPages = 1,
        )

        val reconciled = LayoutOrganizer.reconcile(
            current = current,
            installedApps = apps,
            grid = grid4x5,
            autoCompact = false,
            keepDockSeparate = true,
        )

        assertEquals(listOf("Browser"), reconciled.dockItems.map { it.label })
        assertEquals(0, reconciled.dockItems.first().slot)
        assertEquals(listOf("Maps"), reconciled.placements.map { it.label })
    }

    @Test
    fun sortAndCompact_keepsPinnedFavoritesAtTopOfPage1InPinOrderWithNoGaps() {
        val apps = listOf(
            app("alpha", "Alpha"),
            app("zebra", "Zebra"),
            app("beta", "Beta"),
            app("notes", "Notes"),
            app("maps", "Maps"),
            app("delta", "Delta"),
        )
        var layout = LayoutOrganizer.createInitialLayout(apps, grid4x5, keepDockSeparate = false)

        // Pin 3 apps in non-alphabetical order: Zebra, Notes, Maps
        layout = LayoutOrganizer.togglePinToPage1(layout, apps[1], apps, grid4x5, keepDockSeparate = false).first
        layout = LayoutOrganizer.togglePinToPage1(layout, apps[3], apps, grid4x5, keepDockSeparate = false).first
        layout = LayoutOrganizer.togglePinToPage1(layout, apps[4], apps, grid4x5, keepDockSeparate = false).first

        val compacted = LayoutOrganizer.sortAndCompact(layout, apps, grid4x5, keepDockSeparate = false)
        val ordered = compacted.state.placements.map { it.label }

        assertEquals(listOf("Zebra", "Notes", "Maps", "Alpha", "Beta", "Delta"), ordered)
        assertTrue(compacted.state.placements.take(3).all { it.isPinned && it.page == 0 })
        assertTrue(compacted.state.placements.drop(3).none { it.isPinned })
        assertEquals(0, LayoutOrganizer.countEmptyGaps(compacted.state.placements, grid4x5, compacted.state.totalPages))
    }

    @Test
    fun sortAndCompact_reservesWidgetCellsAndFlowsPinsAndAppsAroundThem() {
        val apps = listOf(
            app("alpha", "Alpha"),
            app("zebra", "Zebra"),
            app("beta", "Beta"),
            app("gamma", "Gamma"),
            app("delta", "Delta"),
        )
        val initial = LayoutOrganizer.createInitialLayout(apps, grid4x5, keepDockSeparate = false)
        val pinned = LayoutOrganizer.togglePinToPage1(initial, apps[1], apps, grid4x5, keepDockSeparate = false).first

        // Place a 2x2 widget at top-left (page 0, row 0, col 0)
        val widget = com.tidyhome.launcher.model.WidgetPlacement(
            appWidgetId = 77,
            packageName = "com.example.alpha",
            providerClass = "ClockWidget",
            label = "Clock Widget",
            page = 0,
            row = 0,
            col = 0,
            colSpan = 2,
            rowSpan = 2,
        )
        val withWidget = LayoutOrganizer.addWidget(pinned, apps, widget, grid4x5, keepDockSeparate = false)

        // Pinned "Zebra" should skip the 2x2 widget cells and land at (page=0, row=0, col=2)
        val zebraPlacement = withWidget.placements.first { it.label == "Zebra" }
        assertEquals(0, zebraPlacement.page)
        assertEquals(0, zebraPlacement.row)
        assertEquals(2, zebraPlacement.col)
        assertTrue(zebraPlacement.isPinned)

        // No icon overlaps any widget cell
        val reserved = LayoutOrganizer.reservedWidgetCells(withWidget.widgets, grid4x5)
        assertTrue(withWidget.placements.none { Triple(it.page, it.row, it.col) in reserved })

        // Gap count ignores widget cells
        assertEquals(0, LayoutOrganizer.countEmptyGaps(withWidget.placements, grid4x5, withWidget.totalPages, withWidget.widgets))

        // Resize widget to 4x1 and confirm no overlaps & still 0 gaps
        val resized = LayoutOrganizer.resizeWidget(withWidget, apps, 77, 4, 1, grid4x5, keepDockSeparate = false)
        assertEquals(4, resized.widgets.first().colSpan)
        assertEquals(1, resized.widgets.first().rowSpan)
        assertEquals(0, LayoutOrganizer.countEmptyGaps(resized.placements, grid4x5, resized.totalPages, resized.widgets))

        // Remove widget and confirm Zebra returns to (0, 0)
        val removed = LayoutOrganizer.removeWidget(resized, apps, 77, grid4x5, keepDockSeparate = false)
        assertTrue(removed.widgets.isEmpty())
        val zebraAfter = removed.placements.first { it.label == "Zebra" }
        assertEquals(0, zebraAfter.row)
        assertEquals(0, zebraAfter.col)
    }

    @Test
    fun sortApps_byInstallDateAndSize_ordersDescendingWithAlphabeticalTieBreak() {
        val apps = listOf(
            AppInfo("com.example.zebra", "Main", "Zebra", installTimeMs = 9_000L, sizeBytes = 10_000L),
            AppInfo("com.example.beta", "Main", "Beta", installTimeMs = 5_000L, sizeBytes = 100_000L),
            AppInfo("com.example.alpha", "Main", "Alpha", installTimeMs = 5_000L, sizeBytes = 100_000L),
            AppInfo("com.example.huge", "Main", "Huge", installTimeMs = 2_000L, sizeBytes = 900_000L),
        )

        val byDate = LayoutOrganizer.sortApps(apps, com.tidyhome.launcher.model.SortMode.INSTALL_DATE)
        assertEquals(listOf("Zebra", "Alpha", "Beta", "Huge"), byDate.map { it.label })

        val bySize = LayoutOrganizer.sortApps(apps, com.tidyhome.launcher.model.SortMode.SIZE)
        assertEquals(listOf("Huge", "Alpha", "Beta", "Zebra"), bySize.map { it.label })

        val byAz = LayoutOrganizer.sortApps(apps, com.tidyhome.launcher.model.SortMode.ALPHABETICAL)
        assertEquals(listOf("Alpha", "Beta", "Huge", "Zebra"), byAz.map { it.label })
    }

    @Test
    fun sortAndCompact_bySize_keepsPinnedFavoritesAtTopAndSortsRestBySize() {
        val apps = listOf(
            AppInfo("com.example.tiny", "Main", "Tiny", installTimeMs = 1_000L, sizeBytes = 10_000L),
            AppInfo("com.example.medium", "Main", "Medium", installTimeMs = 2_000L, sizeBytes = 200_000L),
            AppInfo("com.example.giant", "Main", "Giant", installTimeMs = 3_000L, sizeBytes = 800_000L),
            AppInfo("com.example.small", "Main", "Small", installTimeMs = 4_000L, sizeBytes = 50_000L),
        )
        var layout = LayoutOrganizer.createInitialLayout(apps, grid4x5, keepDockSeparate = false)
        layout = LayoutOrganizer.togglePinToPage1(layout, apps[0], apps, grid4x5, keepDockSeparate = false).first // Pin Tiny

        val result = LayoutOrganizer.sortAndCompact(
            current = layout,
            installedApps = apps,
            grid = grid4x5,
            keepDockSeparate = false,
            sortMode = com.tidyhome.launcher.model.SortMode.SIZE,
        )

        assertEquals(listOf("Tiny", "Giant", "Medium", "Small"), result.state.placements.map { it.label })
        assertTrue(result.state.placements.first().isPinned)
        assertEquals(0, LayoutOrganizer.countEmptyGaps(result.state.placements, grid4x5, result.state.totalPages))
    }

    @Test
    fun clockConfigAndSortMode_persistViaJsonRoundTrip() {
        val json = kotlinx.serialization.json.Json { encodeDefaults = true; ignoreUnknownKeys = true }
        val original = com.tidyhome.launcher.model.LauncherSettings(
            sortMode = com.tidyhome.launcher.model.SortMode.SIZE,
            clockConfig = com.tidyhome.launcher.model.ClockConfig(
                showClock = true,
                showDate = true,
                use24Hour = true,
                showSeconds = true,
                dateFormat = com.tidyhome.launcher.model.DateFormatStyle.FULL,
                size = com.tidyhome.launcher.model.ClockSize.LARGE,
                alignment = com.tidyhome.launcher.model.ClockAlignment.CENTER,
            ),
        )
        val encoded = json.encodeToString(com.tidyhome.launcher.model.LauncherSettings.serializer(), original)
        val decoded = json.decodeFromString(com.tidyhome.launcher.model.LauncherSettings.serializer(), encoded)
        assertEquals(original, decoded)
    }

    @Test
    fun leftPanelWidget_staysOffGridAndSurvivesSortAndCompact() {
        val apps = listOf(app("alpha", "Alpha"), app("beta", "Beta"))
        val initial = LayoutOrganizer.createInitialLayout(apps, grid4x5, keepDockSeparate = false)
        val feedWidget = com.tidyhome.launcher.model.WidgetPlacement(
            appWidgetId = 99,
            packageName = "com.example.alpha",
            providerClass = "FeedWidget",
            label = "Calendar Agenda",
            page = com.tidyhome.launcher.model.LeftPanelConfig.LEFT_PANEL_PAGE,
            row = 0,
            col = 0,
            colSpan = 4,
            rowSpan = 2,
        )
        val withFeedWidget = LayoutOrganizer.addWidget(initial, apps, feedWidget, grid4x5, keepDockSeparate = false)
        assertEquals(-1, withFeedWidget.widgets.first().page)
        assertTrue(LayoutOrganizer.reservedWidgetCells(withFeedWidget.widgets, grid4x5).isEmpty())

        val compacted = LayoutOrganizer.sortAndCompact(withFeedWidget, apps, grid4x5, keepDockSeparate = false).state
        assertEquals(1, compacted.widgets.size)
        assertEquals(-1, compacted.widgets.first().page)
        assertEquals(0, compacted.placements.first().row)
        assertEquals(0, compacted.placements.first().col)
    }
}
