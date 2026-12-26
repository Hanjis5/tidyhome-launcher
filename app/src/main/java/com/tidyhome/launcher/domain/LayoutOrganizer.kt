package com.tidyhome.launcher.domain

import com.tidyhome.launcher.model.AppInfo
import com.tidyhome.launcher.model.DockItem
import com.tidyhome.launcher.model.HomePlacement
import com.tidyhome.launcher.model.LauncherLayoutState
import java.text.Collator
import java.util.Locale

data class GridDimensions(
    val columns: Int,
    val rows: Int,
    val dockCount: Int,
) {
    val cellsPerPage: Int
        get() = (columns.coerceAtLeast(1)) * (rows.coerceAtLeast(1))
}

data class CompactionResult(
    val state: LauncherLayoutState,
    val removedDeadCount: Int,
    val emptyGapsClosed: Int,
    val pagesBefore: Int,
    val pagesAfter: Int,
)

/**
 * Pure domain logic for managing home page grids, dock pinning, dead-icon pruning,
 * and one-tap alphabetical sorting + gap-free page compaction.
 *
 * Kept Android-free so every edge case is directly unit-testable on the JVM.
 */
object LayoutOrganizer {

    private val collator: Collator = Collator.getInstance(Locale.getDefault()).apply {
        strength = Collator.PRIMARY
    }

    /**
     * Sorts apps alphabetically (case-insensitive, locale-aware) with deterministic tie-breaking.
     */
    fun sortAppsAlphabetically(apps: List<AppInfo>): List<AppInfo> =
        apps.sortedWith(
            Comparator { a, b ->
                val byLabel = collator.compare(a.label, b.label)
                if (byLabel != 0) byLabel
                else a.componentKey.compareTo(b.componentKey)
            },
        )

    /**
     * Builds a clean initial layout for first launch.
     * Picks up to [grid.dockCount] apps for the dock, and lays out the rest (or all) A–Z.
     */
    fun createInitialLayout(
        installedApps: List<AppInfo>,
        grid: GridDimensions,
        keepDockSeparate: Boolean = true,
        nowMs: Long = System.currentTimeMillis(),
    ): LauncherLayoutState {
        val dockApps = pickDefaultDockApps(installedApps, grid.dockCount)
        val dockItems = dockApps.mapIndexed { index, app ->
            DockItem(
                componentKey = app.componentKey,
                packageName = app.packageName,
                activityName = app.activityName,
                label = app.label,
                slot = index,
            )
        }
        val dockKeys = if (keepDockSeparate) dockItems.map { it.componentKey }.toSet() else emptySet()
        val homeCandidates = sortAppsAlphabetically(installedApps.filterNot { it.componentKey in dockKeys })

        val placements = packSequentially(homeCandidates, grid)
        val totalPages = computeTotalPages(placements)

        return LauncherLayoutState(
            placements = placements,
            dockItems = dockItems,
            totalPages = totalPages,
            lastCompactedEpochMs = nowMs,
        )
    }

    /**
     * Reconciles a persisted layout against currently installed apps:
     * - Removes dead/uninstalled icons from both home pages and dock
     * - Refreshes labels in case an app was updated/renamed
     * - Adds newly installed apps to the first open slot (or re-sorts & compacts if autoCompact is true)
     */
    fun reconcile(
        current: LauncherLayoutState,
        installedApps: List<AppInfo>,
        grid: GridDimensions,
        autoCompact: Boolean,
        keepDockSeparate: Boolean,
        nowMs: Long = System.currentTimeMillis(),
    ): LauncherLayoutState {
        val byKey = installedApps.associateBy { it.componentKey }

        // Keep surviving dock items in order and refresh labels
        val survivingDock = current.dockItems
            .filter { it.componentKey in byKey }
            .sortedBy { it.slot }
            .take(grid.dockCount.coerceAtLeast(0))
            .mapIndexed { idx, item ->
                val live = byKey.getValue(item.componentKey)
                item.copy(label = live.label, slot = idx)
            }

        val dockKeys = if (keepDockSeparate) survivingDock.map { it.componentKey }.toSet() else emptySet()

        // Keep surviving home placements, clamp out-of-bounds if grid shrank, refresh labels
        val survivingHome = current.placements
            .filter { it.componentKey in byKey && it.componentKey !in dockKeys }
            .distinctBy { it.componentKey }
            .map { placement ->
                val live = byKey.getValue(placement.componentKey)
                placement.copy(label = live.label)
            }

        val placedKeys = survivingHome.map { it.componentKey }.toSet()
        val newlyInstalled = sortAppsAlphabetically(
            installedApps.filter { it.componentKey !in placedKeys && it.componentKey !in dockKeys },
        )

        if (autoCompact) {
            val allHomeApps = sortAppsAlphabetically(
                installedApps.filterNot { it.componentKey in dockKeys },
            )
            val packed = packSequentially(allHomeApps, grid)
            return LauncherLayoutState(
                placements = packed,
                dockItems = survivingDock,
                totalPages = computeTotalPages(packed),
                lastCompactedEpochMs = nowMs,
            )
        }

        // Non-compact mode: preserve existing positions that still fit, place new apps into first free slots
        val occupied = mutableSetOf<Triple<Int, Int, Int>>()
        val kept = mutableListOf<HomePlacement>()
        val overflow = mutableListOf<AppInfo>()

        for (p in survivingHome) {
            val coord = Triple(p.page, p.row, p.col)
            val inBounds = p.page >= 0 && p.row in 0 until grid.rows && p.col in 0 until grid.columns
            if (inBounds && occupied.add(coord)) {
                kept.add(p)
            } else {
                overflow.add(byKey.getValue(p.componentKey))
            }
        }

        val toPlace = overflow + newlyInstalled
        val placedNew = placeIntoFirstOpenSlots(toPlace, occupied, grid)
        val combined = kept + placedNew

        return LauncherLayoutState(
            placements = combined,
            dockItems = survivingDock,
            totalPages = computeTotalPages(combined),
            lastCompactedEpochMs = current.lastCompactedEpochMs,
        )
    }

    /**
     * One-tap Sort A–Z & Compact:
     * - Eliminates any dead/uninstalled icons
     * - Eliminates all empty gaps within and between pages
     * - Eliminates empty trailing and intermediate pages
     * - Sorts every home screen icon alphabetically from Page 0 (row 0, col 0) onward
     */
    fun sortAndCompact(
        current: LauncherLayoutState,
        installedApps: List<AppInfo>,
        grid: GridDimensions,
        keepDockSeparate: Boolean,
        nowMs: Long = System.currentTimeMillis(),
    ): CompactionResult {
        val byKey = installedApps.associateBy { it.componentKey }
        val pagesBefore = (current.placements.maxOfOrNull { it.page + 1 } ?: current.totalPages).coerceAtLeast(1)
        val gapsBefore = countEmptyGaps(current.placements, grid, pagesBefore)

        val survivingDock = current.dockItems
            .filter { it.componentKey in byKey }
            .sortedBy { it.slot }
            .take(grid.dockCount.coerceAtLeast(0))
            .mapIndexed { idx, item ->
                item.copy(label = byKey.getValue(item.componentKey).label, slot = idx)
            }
        val deadDock = current.dockItems.count { it.componentKey !in byKey }
        val deadHome = current.placements.count { it.componentKey !in byKey }

        val dockKeys = if (keepDockSeparate) survivingDock.map { it.componentKey }.toSet() else emptySet()
        val homeApps = sortAppsAlphabetically(installedApps.filterNot { it.componentKey in dockKeys })
        val packed = packSequentially(homeApps, grid)
        val pagesAfter = computeTotalPages(packed)

        return CompactionResult(
            state = LauncherLayoutState(
                placements = packed,
                dockItems = survivingDock,
                totalPages = pagesAfter,
                lastCompactedEpochMs = nowMs,
            ),
            removedDeadCount = deadDock + deadHome,
            emptyGapsClosed = gapsBefore,
            pagesBefore = pagesBefore,
            pagesAfter = pagesAfter,
        )
    }

    /**
     * Pins or unpins an app in the dock, updating home placement cleanly.
     */
    fun toggleDockPin(
        current: LauncherLayoutState,
        app: AppInfo,
        grid: GridDimensions,
        keepDockSeparate: Boolean,
    ): LauncherLayoutState {
        val alreadyPinned = current.dockItems.any { it.componentKey == app.componentKey }
        return if (alreadyPinned) {
            val remainingDock = current.dockItems
                .filterNot { it.componentKey == app.componentKey }
                .sortedBy { it.slot }
                .mapIndexed { idx, item -> item.copy(slot = idx) }
            val occupied = current.placements.map { Triple(it.page, it.row, it.col) }.toMutableSet()
            val newPlacement = if (current.placements.none { it.componentKey == app.componentKey }) {
                placeIntoFirstOpenSlots(listOf(app), occupied, grid)
            } else emptyList()
            val placements = current.placements + newPlacement
            current.copy(
                dockItems = remainingDock,
                placements = placements,
                totalPages = computeTotalPages(placements),
            )
        } else {
            val nextSlot = current.dockItems.size
            if (nextSlot >= grid.dockCount) {
                // Replace the last dock slot if full so user action always has clear effect
                val trimmed = current.dockItems.sortedBy { it.slot }.dropLast(1)
                val updatedDock = (trimmed + DockItem(app.componentKey, app.packageName, app.activityName, app.label, trimmed.size))
                    .mapIndexed { idx, item -> item.copy(slot = idx) }
                val placements = if (keepDockSeparate) {
                    current.placements.filterNot { it.componentKey == app.componentKey }
                } else current.placements
                current.copy(
                    dockItems = updatedDock,
                    placements = placements,
                    totalPages = computeTotalPages(placements),
                )
            } else {
                val updatedDock = current.dockItems + DockItem(
                    componentKey = app.componentKey,
                    packageName = app.packageName,
                    activityName = app.activityName,
                    label = app.label,
                    slot = nextSlot,
                )
                val placements = if (keepDockSeparate) {
                    current.placements.filterNot { it.componentKey == app.componentKey }
                } else current.placements
                current.copy(
                    dockItems = updatedDock,
                    placements = placements,
                    totalPages = computeTotalPages(placements),
                )
            }
        }
    }

    /**
     * Counts empty slots strictly preceding the last occupied slot across all pages,
     * plus any completely empty trailing pages beyond total needed.
     */
    fun countEmptyGaps(
        placements: List<HomePlacement>,
        grid: GridDimensions,
        declaredPages: Int = computeTotalPages(placements),
    ): Int {
        if (placements.isEmpty()) return 0
        val cellsPerPage = grid.cellsPerPage
        val occupiedIndices = placements.mapNotNull { p ->
            if (p.page < 0 || p.row !in 0 until grid.rows || p.col !in 0 until grid.columns) null
            else p.page * cellsPerPage + p.row * grid.columns + p.col
        }.toSet()
        if (occupiedIndices.isEmpty()) return 0
        val lastIndex = occupiedIndices.max()
        val gapsBeforeLast = (0..lastIndex).count { it !in occupiedIndices }
        val neededPages = (lastIndex / cellsPerPage) + 1
        val extraEmptyPages = (declaredPages - neededPages).coerceAtLeast(0)
        return gapsBeforeLast + extraEmptyPages * cellsPerPage
    }

    fun computeTotalPages(placements: List<HomePlacement>): Int =
        (placements.maxOfOrNull { it.page + 1 } ?: 1).coerceAtLeast(1)

    private fun packSequentially(apps: List<AppInfo>, grid: GridDimensions): List<HomePlacement> {
        val cellsPerPage = grid.cellsPerPage
        return apps.mapIndexed { index, app ->
            val page = index / cellsPerPage
            val slotInPage = index % cellsPerPage
            val row = slotInPage / grid.columns
            val col = slotInPage % grid.columns
            HomePlacement(
                componentKey = app.componentKey,
                packageName = app.packageName,
                activityName = app.activityName,
                label = app.label,
                page = page,
                row = row,
                col = col,
            )
        }
    }

    private fun placeIntoFirstOpenSlots(
        apps: List<AppInfo>,
        occupied: MutableSet<Triple<Int, Int, Int>>,
        grid: GridDimensions,
    ): List<HomePlacement> {
        val placed = mutableListOf<HomePlacement>()
        var page = 0
        var row = 0
        var col = 0
        for (app in apps) {
            while (!occupied.add(Triple(page, row, col))) {
                col++
                if (col >= grid.columns) {
                    col = 0
                    row++
                    if (row >= grid.rows) {
                        row = 0
                        page++
                    }
                }
            }
            placed.add(
                HomePlacement(
                    componentKey = app.componentKey,
                    packageName = app.packageName,
                    activityName = app.activityName,
                    label = app.label,
                    page = page,
                    row = row,
                    col = col,
                ),
            )
        }
        return placed
    }

    private fun pickDefaultDockApps(installedApps: List<AppInfo>, dockCount: Int): List<AppInfo> {
        if (dockCount <= 0 || installedApps.isEmpty()) return emptyList()
        val preferredKeywords = listOf("phone", "dialer", "messages", "sms", "chrome", "browser", "camera", "gmail", "mail")
        val preferred = mutableListOf<AppInfo>()
        for (kw in preferredKeywords) {
            if (preferred.size >= dockCount) break
            val match = installedApps.firstOrNull { app ->
                app !in preferred &&
                    (app.label.lowercase(Locale.US).contains(kw) || app.packageName.lowercase(Locale.US).contains(kw))
            }
            if (match != null) preferred.add(match)
        }
        if (preferred.size < dockCount) {
            val remaining = sortAppsAlphabetically(installedApps.filterNot { it in preferred })
            preferred.addAll(remaining.take(dockCount - preferred.size))
        }
        return preferred.take(dockCount)
    }
}
