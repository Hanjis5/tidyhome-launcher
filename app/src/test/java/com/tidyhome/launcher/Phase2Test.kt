package com.tidyhome.launcher

import com.tidyhome.launcher.data.BackupImportResult
import com.tidyhome.launcher.data.BundledThemes
import com.tidyhome.launcher.data.LayoutBackupSerializer
import com.tidyhome.launcher.domain.AppCategorizer
import com.tidyhome.launcher.domain.GridDimensions
import com.tidyhome.launcher.domain.LayoutOrganizer
import com.tidyhome.launcher.model.AppInfo
import com.tidyhome.launcher.model.ContextConfig
import com.tidyhome.launcher.model.DayContext
import com.tidyhome.launcher.model.LauncherBackupBundle
import com.tidyhome.launcher.model.LauncherSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase2Test {

    private val grid = GridDimensions(columns = 4, rows = 5, dockCount = 4)

    private fun app(pkg: String, label: String) = AppInfo(
        packageName = pkg,
        activityName = "Main",
        label = label,
    )

    @Test
    fun autoFolders_groupsKnownCategoriesLeavesUncategorizedAndPinsAloneAndCompacts() {
        val spotify = app("com.spotify.music", "Spotify")
        val youtube = app("com.google.android.youtube", "YouTube")
        val gmail = app("com.google.android.gm", "Gmail")
        val calendar = app("com.google.android.calendar", "Calendar")
        val mystery = app("com.indie.zzqx", "ZZQX") // uncategorized

        val apps = listOf(spotify, youtube, gmail, calendar, mystery)
        assertNull(AppCategorizer.categorize(mystery))

        var layout = LayoutOrganizer.createInitialLayout(apps, grid, keepDockSeparate = false)
        // Pin Spotify so it must stay exempt from auto-foldering
        layout = LayoutOrganizer.togglePinToPage1(layout, spotify, apps, grid, keepDockSeparate = false).first

        val foldered = LayoutOrganizer.autoFolderByCategory(layout, apps, grid, keepDockSeparate = false)

        // Spotify was pinned, so only YouTube remains in Media (< 2) -> no Media folder created!
        assertTrue(foldered.folders.none { it.name == "Media" })
        // Gmail + Calendar -> Productivity folder (1 cell!)
        assertEquals(listOf("Productivity"), foldered.folders.map { it.name })
        assertEquals(2, foldered.folders.first().memberComponentKeys.size)
        // Pinned Spotify stays at (0,0), Productivity folder takes 1 cell right after, mystery stays ungrouped
        assertEquals("Spotify", foldered.placements.first { it.row == 0 && it.col == 0 }.label)
        assertTrue(foldered.placements.any { it.label == "ZZQX" })
        assertEquals(
            0,
            LayoutOrganizer.countEmptyGaps(
                placements = foldered.placements,
                grid = grid,
                declaredPages = foldered.totalPages,
                widgets = foldered.widgets,
                folders = foldered.folders,
            ),
        )

        // Rename, pull out, and ungroup
        val renamed = LayoutOrganizer.renameFolder(foldered, foldered.folders.first().id, "Work")
        assertEquals("Work", renamed.folders.first().name)
        val ungrouped = LayoutOrganizer.ungroupAllFolders(renamed, apps, grid, keepDockSeparate = false)
        assertTrue(ungrouped.folders.isEmpty())
    }

    @Test
    fun contextConfig_flipsByHourAndRespectsManualOverride() {
        val cfg = ContextConfig(enabled = true)
        assertEquals(DayContext.MORNING, cfg.activeContext(6))
        assertEquals(DayContext.WORKDAY, cfg.activeContext(10))
        assertEquals(DayContext.EVENING, cfg.activeContext(18))
        assertEquals(DayContext.NIGHT, cfg.activeContext(23))
        assertEquals(DayContext.NIGHT, cfg.activeContext(2))

        val overridden = cfg.copy(manualOverride = DayContext.EVENING)
        assertEquals(DayContext.EVENING, overridden.activeContext(6))
    }

    @Test
    fun backupRestore_skipsMissingAppsReportsThemAndCompactsGaps() {
        val a = app("com.google.android.gm", "Gmail")
        val b = app("com.google.android.calendar", "Calendar")
        val gone = app("com.removed.oldapp", "OldApp")

        val layout = LayoutOrganizer.autoFolderByCategory(
            current = LayoutOrganizer.createInitialLayout(listOf(a, b, gone), grid, keepDockSeparate = false),
            installedApps = listOf(a, b, gone),
            grid = grid,
            keepDockSeparate = false,
        )
        val bundle = LauncherBackupBundle(
            exportedAtEpochMs = 1234L,
            layout = layout,
            settings = LauncherSettings(activeThemeId = BundledThemes.croissantRover.id),
            activeThemeSnapshot = BundledThemes.croissantRover,
        )
        val raw = LayoutBackupSerializer.encode(bundle)

        // Restore onto a device where OldApp is missing
        val result = LayoutBackupSerializer.decodeAndRestore(
            rawJson = raw,
            installedApps = listOf(a, b),
            grid = grid,
        )
        assertTrue(result is BackupImportResult.Success)
        val success = result as BackupImportResult.Success
        assertEquals(1, success.skippedMissingCount)
        assertTrue(success.skippedMissingLabels.contains("OldApp"))
        assertEquals(BundledThemes.croissantRover.id, success.bundle.settings.activeThemeId)
        assertEquals(
            0,
            LayoutOrganizer.countEmptyGaps(
                placements = success.restoredLayout.placements,
                grid = grid,
                declaredPages = success.restoredLayout.totalPages,
                widgets = success.restoredLayout.widgets,
                folders = success.restoredLayout.folders,
            ),
        )
    }
}
