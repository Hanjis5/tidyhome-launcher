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
}
