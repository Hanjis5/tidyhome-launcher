package com.tidyhome.launcher.domain

import com.tidyhome.launcher.model.AppInfo
import com.tidyhome.launcher.model.DockItem
import com.tidyhome.launcher.model.HomeFolder
import com.tidyhome.launcher.model.HomePlacement
import com.tidyhome.launcher.model.LauncherLayoutState
import com.tidyhome.launcher.model.SortMode
import com.tidyhome.launcher.model.WidgetPlacement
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
 * Pure domain logic for managing home page grids, sticky page-1 favorites,
 * widget cell reservations, dock pinning, dead-icon pruning, and one-tap
 * sorting (A–Z, Date, Size) + gap-free page compaction.
 *
 * Kept Android-free so every edge case is directly unit-testable on the JVM.
 */
object LayoutOrganizer {

    private val collator: Collator = Collator.getInstance(Locale.getDefault()).apply {
        strength = Collator.PRIMARY
    }

    /**
     * Sorts apps using the selected [sortMode] with deterministic alphabetical tie-breaking.
     */
    fun sortApps(apps: List<AppInfo>, sortMode: SortMode = SortMode.ALPHABETICAL): List<AppInfo> =
        when (sortMode) {
            SortMode.ALPHABETICAL -> sortAppsAlphabetically(apps)
            SortMode.INSTALL_DATE -> apps.sortedWith(
                Comparator { a, b ->
                    val byDate = b.installTimeMs.compareTo(a.installTimeMs)
                    if (byDate != 0) byDate
                    else {
                        val byLabel = collator.compare(a.label, b.label)
                        if (byLabel != 0) byLabel else a.componentKey.compareTo(b.componentKey)
                    }
                },
            )
            SortMode.SIZE -> apps.sortedWith(
                Comparator { a, b ->
                    val bySize = b.sizeBytes.compareTo(a.sizeBytes)
                    if (bySize != 0) bySize
                    else {
                        val byLabel = collator.compare(a.label, b.label)
                        if (byLabel != 0) byLabel else a.componentKey.compareTo(b.componentKey)
                    }
                },
            )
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

        val placements = packAroundReserved(
            orderedApps = homeCandidates,
            pinnedKeys = emptySet(),
            widgets = emptyList(),
            grid = grid,
        )
        val totalPages = computeTotalPages(placements, emptyList())

        return LauncherLayoutState(
            placements = placements,
            dockItems = dockItems,
            pinnedHomeKeys = emptyList(),
            widgets = emptyList(),
            totalPages = totalPages,
            lastCompactedEpochMs = nowMs,
        )
    }

    /**
     * Reconciles a persisted layout against currently installed apps:
     * - Removes dead/uninstalled icons from home pages, pinned favorites, and dock
     * - Removes widgets belonging to uninstalled packages
     * - Refreshes labels in case an app was updated/renamed
     * - Keeps sticky pinned apps at the top of page 1 in pin order and widgets in their reserved cells
     * - Adds newly installed apps (or re-sorts & compacts around pins & widgets if autoCompact is true)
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
        val installedPackages = installedApps.map { it.packageName }.toSet()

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

        // Keep surviving pinned favorites in exact pin order (excluding dock if separate)
        val survivingPinnedKeys = current.pinnedHomeKeys
            .distinct()
            .filter { it in byKey && it !in dockKeys }
        val pinnedKeySet = survivingPinnedKeys.toSet()

        // Keep surviving folders (prune dead/dock/pinned members, drop empty folders)
        val survivingFolders = current.folders.mapNotNull { folder ->
            val liveMembers = folder.memberComponentKeys
                .distinct()
                .filter { it in byKey && it !in dockKeys && it !in pinnedKeySet }
            if (liveMembers.isEmpty()) null else folder.copy(memberComponentKeys = liveMembers)
        }
        val folderMemberKeys = survivingFolders.flatMap { it.memberComponentKeys }.toSet()

        // Keep widgets whose package is still installed, clamped to current grid bounds
        val survivingWidgets = current.widgets
            .filter { it.packageName in installedPackages }
            .map { clampWidgetToGrid(it, grid) }
        val widgetOccupied = reservedWidgetCells(survivingWidgets, grid)

        if (autoCompact) {
            val pinnedApps = survivingPinnedKeys.map { byKey.getValue(it) }
            val unpinnedApps = sortAppsAlphabetically(
                installedApps.filter {
                    it.componentKey !in dockKeys &&
                        it.componentKey !in pinnedKeySet &&
                        it.componentKey !in folderMemberKeys
                },
            )
            val (packed, placedFolders) = packAppsAndFoldersAroundReserved(
                pinnedApps = pinnedApps,
                folders = survivingFolders.sortedBy { it.name.lowercase(Locale.getDefault()) },
                unpinnedApps = unpinnedApps,
                pinnedKeys = pinnedKeySet,
                widgets = survivingWidgets,
                grid = grid,
            )
            return LauncherLayoutState(
                placements = packed,
                dockItems = survivingDock,
                pinnedHomeKeys = survivingPinnedKeys,
                folders = placedFolders,
                widgets = survivingWidgets,
                totalPages = computeTotalPages(packed, survivingWidgets, placedFolders),
                lastCompactedEpochMs = nowMs,
            )
        }

        // Non-compact mode: preserve existing positions that still fit & don't overlap widgets/folders
        val occupied = widgetOccupied.toMutableSet()
        val keptFolders = mutableListOf<HomeFolder>()
        for (folder in survivingFolders) {
            val coord = Triple(folder.page, folder.row, folder.col)
            val inBounds = folder.page >= 0 && folder.row in 0 until grid.rows && folder.col in 0 until grid.columns
            if (inBounds && occupied.add(coord)) {
                keptFolders.add(folder)
            } else {
                val free = firstOpenCell(occupied, grid)
                keptFolders.add(folder.copy(page = free.first, row = free.second, col = free.third))
            }
        }

        val survivingHome = current.placements
            .filter { it.componentKey in byKey && it.componentKey !in dockKeys && it.componentKey !in folderMemberKeys }
            .distinctBy { it.componentKey }
            .map { placement ->
                val live = byKey.getValue(placement.componentKey)
                placement.copy(
                    label = live.label,
                    isPinned = placement.componentKey in pinnedKeySet,
                )
            }

        val placedKeys = survivingHome.map { it.componentKey }.toSet()
        val newlyInstalled = sortAppsAlphabetically(
            installedApps.filter {
                it.componentKey !in placedKeys &&
                    it.componentKey !in dockKeys &&
                    it.componentKey !in folderMemberKeys
            },
        )

        val kept = mutableListOf<HomePlacement>()
        val overflow = mutableListOf<AppInfo>()

        for (p in survivingHome.sortedByDescending { it.isPinned }) {
            val coord = Triple(p.page, p.row, p.col)
            val inBounds = p.page >= 0 && p.row in 0 until grid.rows && p.col in 0 until grid.columns
            if (inBounds && occupied.add(coord)) {
                kept.add(p)
            } else {
                overflow.add(byKey.getValue(p.componentKey))
            }
        }

        val toPlace = overflow + newlyInstalled
        val placedNew = placeIntoFirstOpenSlots(toPlace, pinnedKeySet, occupied, grid)
        val combined = kept + placedNew

        return LauncherLayoutState(
            placements = combined,
            dockItems = survivingDock,
            pinnedHomeKeys = survivingPinnedKeys,
            folders = keptFolders,
            widgets = survivingWidgets,
            totalPages = computeTotalPages(combined, survivingWidgets, keptFolders),
            lastCompactedEpochMs = current.lastCompactedEpochMs,
        )
    }

    /**
     * One-tap Sort A–Z & Compact:
     * - Eliminates any dead/uninstalled icons (and widgets for uninstalled apps)
     * - Keeps sticky favorites pinned at the top of page 1 in exact pin order (exempt from sorting!)
     * - Keeps widgets in their reserved cells
     * - Sorts every remaining home screen icon alphabetically around pins and widgets with zero gaps
     * - Eliminates empty trailing and intermediate pages
     */
    fun sortAndCompact(
        current: LauncherLayoutState,
        installedApps: List<AppInfo>,
        grid: GridDimensions,
        keepDockSeparate: Boolean,
        sortMode: SortMode = SortMode.ALPHABETICAL,
        nowMs: Long = System.currentTimeMillis(),
    ): CompactionResult {
        val byKey = installedApps.associateBy { it.componentKey }
        val installedPackages = installedApps.map { it.packageName }.toSet()
        val pagesBefore = computeTotalPages(current.placements, current.widgets).coerceAtLeast(current.totalPages)
        val gapsBefore = countEmptyGaps(current.placements, grid, pagesBefore, current.widgets)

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
        val survivingPinnedKeys = current.pinnedHomeKeys
            .distinct()
            .filter { it in byKey && it !in dockKeys }
        val pinnedKeySet = survivingPinnedKeys.toSet()

        val survivingFolders = current.folders.mapNotNull { folder ->
            val liveMembers = folder.memberComponentKeys
                .distinct()
                .filter { it in byKey && it !in dockKeys && it !in pinnedKeySet }
            if (liveMembers.isEmpty()) null else folder.copy(memberComponentKeys = liveMembers)
        }
        val folderMemberKeys = survivingFolders.flatMap { it.memberComponentKeys }.toSet()

        val survivingWidgets = current.widgets
            .filter { it.packageName in installedPackages }
            .map { if (it.page < 0) it else clampWidgetToGrid(it, grid) }

        val pinnedApps = survivingPinnedKeys.map { byKey.getValue(it) }
        val unpinnedApps = sortApps(
            installedApps.filter {
                it.componentKey !in dockKeys &&
                    it.componentKey !in pinnedKeySet &&
                    it.componentKey !in folderMemberKeys
            },
            sortMode,
        )

        val (packed, placedFolders) = packAppsAndFoldersAroundReserved(
            pinnedApps = pinnedApps,
            folders = survivingFolders.sortedBy { it.name.lowercase(Locale.getDefault()) },
            unpinnedApps = unpinnedApps,
            pinnedKeys = pinnedKeySet,
            widgets = survivingWidgets,
            grid = grid,
        )
        val pagesAfter = computeTotalPages(packed, survivingWidgets, placedFolders)

        return CompactionResult(
            state = LauncherLayoutState(
                placements = packed,
                dockItems = survivingDock,
                pinnedHomeKeys = survivingPinnedKeys,
                folders = placedFolders,
                widgets = survivingWidgets,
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
     * Pins or unpins an app as a sticky favorite at the top of page 1 (in pin order).
     * Immediately repacks around pinned items and widgets so there are no gaps.
     */
    fun togglePinToPage1(
        current: LauncherLayoutState,
        app: AppInfo,
        installedApps: List<AppInfo>,
        grid: GridDimensions,
        keepDockSeparate: Boolean,
        nowMs: Long = System.currentTimeMillis(),
    ): Pair<LauncherLayoutState, Boolean> {
        val isCurrentlyPinned = app.componentKey in current.pinnedHomeKeys
        val updatedPinned = if (isCurrentlyPinned) {
            current.pinnedHomeKeys.filterNot { it == app.componentKey }
        } else {
            current.pinnedHomeKeys + app.componentKey
        }
        val updatedDock = if (!isCurrentlyPinned && keepDockSeparate) {
            current.dockItems
                .filterNot { it.componentKey == app.componentKey }
                .sortedBy { it.slot }
                .mapIndexed { idx, item -> item.copy(slot = idx) }
        } else {
            current.dockItems
        }

        val withUpdatedPins = current.copy(
            pinnedHomeKeys = updatedPinned,
            dockItems = updatedDock,
        )
        val compacted = sortAndCompact(
            current = withUpdatedPins,
            installedApps = installedApps,
            grid = grid,
            keepDockSeparate = keepDockSeparate,
            nowMs = nowMs,
        )
        return compacted.state to !isCurrentlyPinned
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
            val occupied = reservedWidgetCells(current.widgets, grid).toMutableSet()
            occupied.addAll(current.placements.map { Triple(it.page, it.row, it.col) })
            val newPlacement = if (current.placements.none { it.componentKey == app.componentKey }) {
                placeIntoFirstOpenSlots(listOf(app), current.pinnedHomeKeys.toSet(), occupied, grid)
            } else emptyList()
            val placements = current.placements + newPlacement
            current.copy(
                dockItems = remainingDock,
                placements = placements,
                totalPages = computeTotalPages(placements, current.widgets),
            )
        } else {
            val updatedPinnedHome = if (keepDockSeparate) {
                current.pinnedHomeKeys.filterNot { it == app.componentKey }
            } else current.pinnedHomeKeys

            val trimmed = if (current.dockItems.size >= grid.dockCount) {
                current.dockItems.sortedBy { it.slot }.dropLast(1)
            } else {
                current.dockItems.sortedBy { it.slot }
            }
            val updatedDock = (trimmed + DockItem(app.componentKey, app.packageName, app.activityName, app.label, trimmed.size))
                .mapIndexed { idx, item -> item.copy(slot = idx) }
            val placements = if (keepDockSeparate) {
                current.placements.filterNot { it.componentKey == app.componentKey }
            } else current.placements
            current.copy(
                dockItems = updatedDock,
                pinnedHomeKeys = updatedPinnedHome,
                placements = placements,
                totalPages = computeTotalPages(placements, current.widgets),
            )
        }
    }

    /**
     * Finds the first available (row, col) on the preferred page (or a later page) that fits [colSpan] x [rowSpan].
     */
    fun addWidget(
        current: LauncherLayoutState,
        installedApps: List<AppInfo>,
        widget: WidgetPlacement,
        grid: GridDimensions,
        keepDockSeparate: Boolean,
        nowMs: Long = System.currentTimeMillis(),
    ): LauncherLayoutState {
        if (widget.page < 0) {
            val leftWidget = widget.copy(
                page = com.tidyhome.launcher.model.LeftPanelConfig.LEFT_PANEL_PAGE,
                row = widget.row.coerceAtLeast(0),
                col = 0,
                colSpan = widget.colSpan.coerceIn(1, grid.columns),
                rowSpan = widget.rowSpan.coerceIn(1, grid.rows),
            )
            val updatedWidgets = current.widgets.filterNot { it.appWidgetId == leftWidget.appWidgetId } + leftWidget
            return current.copy(widgets = updatedWidgets)
        }
        val clamped = clampWidgetToGrid(widget, grid)
        val placed = findWidgetSlot(
            preferredPage = clamped.page.coerceAtLeast(0),
            preferredRow = clamped.row.coerceIn(0, grid.rows - 1),
            preferredCol = clamped.col.coerceIn(0, grid.columns - 1),
            colSpan = clamped.colSpan,
            rowSpan = clamped.rowSpan,
            existingWidgets = current.widgets,
            grid = grid,
        )
        val newWidget = clamped.copy(page = placed.first, row = placed.second, col = placed.third)
        val updatedWidgets = current.widgets.filterNot { it.appWidgetId == newWidget.appWidgetId } + newWidget
        return sortAndCompact(
            current = current.copy(widgets = updatedWidgets),
            installedApps = installedApps,
            grid = grid,
            keepDockSeparate = keepDockSeparate,
            nowMs = nowMs,
        ).state
    }

    /**
     * Resizes an existing widget (clamped to grid bounds) and repacks icons cleanly around it.
     */
    fun resizeWidget(
        current: LauncherLayoutState,
        installedApps: List<AppInfo>,
        appWidgetId: Int,
        newColSpan: Int,
        newRowSpan: Int,
        grid: GridDimensions,
        keepDockSeparate: Boolean,
        nowMs: Long = System.currentTimeMillis(),
    ): LauncherLayoutState {
        val target = current.widgets.firstOrNull { it.appWidgetId == appWidgetId } ?: return current
        val colSpan = newColSpan.coerceIn(1, grid.columns)
        val rowSpan = newRowSpan.coerceIn(1, grid.rows)
        val col = target.col.coerceIn(0, (grid.columns - colSpan).coerceAtLeast(0))
        val row = target.row.coerceIn(0, (grid.rows - rowSpan).coerceAtLeast(0))
        val updated = target.copy(col = col, row = row, colSpan = colSpan, rowSpan = rowSpan)
        val others = current.widgets.filterNot { it.appWidgetId == appWidgetId }
        val conflict = reservedWidgetCells(others, grid).intersect(reservedWidgetCells(listOf(updated), grid)).isNotEmpty()
        val finalWidget = if (conflict) {
            val slot = findWidgetSlot(target.page, row, col, colSpan, rowSpan, others, grid)
            updated.copy(page = slot.first, row = slot.second, col = slot.third)
        } else updated
        return sortAndCompact(
            current = current.copy(widgets = others + finalWidget),
            installedApps = installedApps,
            grid = grid,
            keepDockSeparate = keepDockSeparate,
            nowMs = nowMs,
        ).state
    }

    fun removeWidget(
        current: LauncherLayoutState,
        installedApps: List<AppInfo>,
        appWidgetId: Int,
        grid: GridDimensions,
        keepDockSeparate: Boolean,
        nowMs: Long = System.currentTimeMillis(),
    ): LauncherLayoutState {
        val updatedWidgets = current.widgets.filterNot { it.appWidgetId == appWidgetId }
        return sortAndCompact(
            current = current.copy(widgets = updatedWidgets),
            installedApps = installedApps,
            grid = grid,
            keepDockSeparate = keepDockSeparate,
            nowMs = nowMs,
        ).state
    }

    /**
     * Counts empty slots strictly preceding the last occupied slot across all pages,
     * ignoring widget-occupied cells so widgets never trigger false "gap" counts.
     */
    fun countEmptyGaps(
        placements: List<HomePlacement>,
        grid: GridDimensions,
        declaredPages: Int = computeTotalPages(placements, emptyList()),
        widgets: List<WidgetPlacement> = emptyList(),
        folders: List<HomeFolder> = emptyList(),
    ): Int {
        if (placements.isEmpty() && widgets.isEmpty() && folders.isEmpty()) return 0
        val cellsPerPage = grid.cellsPerPage
        val occupiedIndices = mutableSetOf<Int>()
        for (p in placements) {
            if (p.page >= 0 && p.row in 0 until grid.rows && p.col in 0 until grid.columns) {
                occupiedIndices.add(p.page * cellsPerPage + p.row * grid.columns + p.col)
            }
        }
        for (f in folders) {
            if (f.page >= 0 && f.row in 0 until grid.rows && f.col in 0 until grid.columns) {
                occupiedIndices.add(f.page * cellsPerPage + f.row * grid.columns + f.col)
            }
        }
        for ((page, row, col) in reservedWidgetCells(widgets, grid)) {
            occupiedIndices.add(page * cellsPerPage + row * grid.columns + col)
        }
        if (occupiedIndices.isEmpty()) return 0
        val lastIndex = occupiedIndices.max()
        val gapsBeforeLast = (0..lastIndex).count { it !in occupiedIndices }
        val neededPages = (lastIndex / cellsPerPage) + 1
        val extraEmptyPages = (declaredPages - neededPages).coerceAtLeast(0)
        return gapsBeforeLast + extraEmptyPages * cellsPerPage
    }

    fun reservedWidgetCells(
        widgets: List<WidgetPlacement>,
        grid: GridDimensions,
    ): Set<Triple<Int, Int, Int>> {
        val cells = mutableSetOf<Triple<Int, Int, Int>>()
        for (w in widgets) {
            if (w.page < 0) continue
            val maxRow = (w.row + w.rowSpan).coerceAtMost(grid.rows)
            val maxCol = (w.col + w.colSpan).coerceAtMost(grid.columns)
            for (r in w.row.coerceAtLeast(0) until maxRow) {
                for (c in w.col.coerceAtLeast(0) until maxCol) {
                    cells.add(Triple(w.page.coerceAtLeast(0), r, c))
                }
            }
        }
        return cells
    }

    /**
     * One-tap auto-folders by category using on-device signals only.
     * - Leaves pinned favorites and dock items untouched.
     * - Leaves uncategorized apps ungrouped.
     * - Only creates a folder when >= 2 apps share a category.
     */
    fun autoFolderByCategory(
        current: LauncherLayoutState,
        installedApps: List<AppInfo>,
        grid: GridDimensions,
        keepDockSeparate: Boolean,
        categoryLookup: (AppInfo) -> String? = { AppCategorizer.categorize(it) },
        nowMs: Long = System.currentTimeMillis(),
    ): LauncherLayoutState {
        val dockKeys = if (keepDockSeparate) current.dockItems.map { it.componentKey }.toSet() else emptySet()
        val pinnedKeys = current.pinnedHomeKeys.toSet()

        val candidates = installedApps.filter {
            it.componentKey !in dockKeys && it.componentKey !in pinnedKeys
        }

        val grouped = candidates
            .mapNotNull { app -> categoryLookup(app)?.let { cat -> cat to app } }
            .groupBy({ it.first }, { it.second })

        val newFolders = grouped
            .filter { (_, apps) -> apps.size >= 2 }
            .entries
            .sortedBy { it.key.lowercase(Locale.getDefault()) }
            .map { (category, apps) ->
                val sortedMembers = sortAppsAlphabetically(apps).map { it.componentKey }
                HomeFolder(
                    id = "folder-${category.lowercase(Locale.getDefault())}",
                    name = category,
                    category = category,
                    memberComponentKeys = sortedMembers,
                )
            }

        return sortAndCompact(
            current = current.copy(folders = newFolders),
            installedApps = installedApps,
            grid = grid,
            keepDockSeparate = keepDockSeparate,
            nowMs = nowMs,
        ).state
    }

    fun ungroupAllFolders(
        current: LauncherLayoutState,
        installedApps: List<AppInfo>,
        grid: GridDimensions,
        keepDockSeparate: Boolean,
        nowMs: Long = System.currentTimeMillis(),
    ): LauncherLayoutState = sortAndCompact(
        current = current.copy(folders = emptyList()),
        installedApps = installedApps,
        grid = grid,
        keepDockSeparate = keepDockSeparate,
        nowMs = nowMs,
    ).state

    fun renameFolder(
        current: LauncherLayoutState,
        folderId: String,
        newName: String,
    ): LauncherLayoutState {
        val trimmed = newName.trim().ifBlank { return current }
        return current.copy(
            folders = current.folders.map { f ->
                if (f.id == folderId) f.copy(name = trimmed) else f
            },
        )
    }

    fun removeAppFromFolder(
        current: LauncherLayoutState,
        installedApps: List<AppInfo>,
        folderId: String,
        componentKey: String,
        grid: GridDimensions,
        keepDockSeparate: Boolean,
        nowMs: Long = System.currentTimeMillis(),
    ): LauncherLayoutState {
        val updatedFolders = current.folders.mapNotNull { folder ->
            if (folder.id != folderId) folder
            else {
                val remaining = folder.memberComponentKeys.filterNot { it == componentKey }
                if (remaining.isEmpty()) null else folder.copy(memberComponentKeys = remaining)
            }
        }
        return sortAndCompact(
            current = current.copy(folders = updatedFolders),
            installedApps = installedApps,
            grid = grid,
            keepDockSeparate = keepDockSeparate,
            nowMs = nowMs,
        ).state
    }

    fun mergeFolders(
        current: LauncherLayoutState,
        installedApps: List<AppInfo>,
        sourceFolderId: String,
        targetFolderId: String,
        grid: GridDimensions,
        keepDockSeparate: Boolean,
        nowMs: Long = System.currentTimeMillis(),
    ): LauncherLayoutState {
        if (sourceFolderId == targetFolderId) return current
        val source = current.folders.firstOrNull { it.id == sourceFolderId } ?: return current
        val target = current.folders.firstOrNull { it.id == targetFolderId } ?: return current
        val mergedMembers = (target.memberComponentKeys + source.memberComponentKeys).distinct()
        val updatedFolders = current.folders
            .filterNot { it.id == sourceFolderId }
            .map { if (it.id == targetFolderId) it.copy(memberComponentKeys = mergedMembers) else it }
        return sortAndCompact(
            current = current.copy(folders = updatedFolders),
            installedApps = installedApps,
            grid = grid,
            keepDockSeparate = keepDockSeparate,
            nowMs = nowMs,
        ).state
    }

    fun splitFolder(
        current: LauncherLayoutState,
        installedApps: List<AppInfo>,
        folderId: String,
        grid: GridDimensions,
        keepDockSeparate: Boolean,
        nowMs: Long = System.currentTimeMillis(),
    ): LauncherLayoutState {
        val updatedFolders = current.folders.filterNot { it.id == folderId }
        return sortAndCompact(
            current = current.copy(folders = updatedFolders),
            installedApps = installedApps,
            grid = grid,
            keepDockSeparate = keepDockSeparate,
            nowMs = nowMs,
        ).state
    }

    fun computeTotalPages(
        placements: List<HomePlacement>,
        widgets: List<WidgetPlacement> = emptyList(),
        folders: List<HomeFolder> = emptyList(),
    ): Int {
        val appPages = placements.maxOfOrNull { it.page + 1 } ?: 1
        val widgetPages = widgets.maxOfOrNull { it.page + 1 } ?: 1
        val folderPages = folders.maxOfOrNull { it.page + 1 } ?: 1
        return maxOf(appPages, widgetPages, folderPages, 1)
    }

    private fun clampWidgetToGrid(widget: WidgetPlacement, grid: GridDimensions): WidgetPlacement {
        val colSpan = widget.colSpan.coerceIn(1, grid.columns)
        val rowSpan = widget.rowSpan.coerceIn(1, grid.rows)
        if (widget.page < 0) {
            return widget.copy(
                page = com.tidyhome.launcher.model.LeftPanelConfig.LEFT_PANEL_PAGE,
                row = widget.row.coerceAtLeast(0),
                col = 0,
                colSpan = colSpan,
                rowSpan = rowSpan,
            )
        }
        val col = widget.col.coerceIn(0, (grid.columns - colSpan).coerceAtLeast(0))
        val row = widget.row.coerceIn(0, (grid.rows - rowSpan).coerceAtLeast(0))
        return widget.copy(
            page = widget.page.coerceAtLeast(0),
            row = row,
            col = col,
            colSpan = colSpan,
            rowSpan = rowSpan,
        )
    }

    private fun findWidgetSlot(
        preferredPage: Int,
        preferredRow: Int,
        preferredCol: Int,
        colSpan: Int,
        rowSpan: Int,
        existingWidgets: List<WidgetPlacement>,
        grid: GridDimensions,
    ): Triple<Int, Int, Int> {
        val occupied = reservedWidgetCells(existingWidgets, grid)
        fun fits(page: Int, row: Int, col: Int): Boolean {
            if (row + rowSpan > grid.rows || col + colSpan > grid.columns) return false
            for (r in row until row + rowSpan) {
                for (c in col until col + colSpan) {
                    if (Triple(page, r, c) in occupied) return false
                }
            }
            return true
        }
        val clampedRow = preferredRow.coerceIn(0, (grid.rows - rowSpan).coerceAtLeast(0))
        val clampedCol = preferredCol.coerceIn(0, (grid.columns - colSpan).coerceAtLeast(0))
        if (fits(preferredPage, clampedRow, clampedCol)) {
            return Triple(preferredPage, clampedRow, clampedCol)
        }
        for (page in preferredPage..preferredPage + 6) {
            for (r in 0..(grid.rows - rowSpan).coerceAtLeast(0)) {
                for (c in 0..(grid.columns - colSpan).coerceAtLeast(0)) {
                    if (fits(page, r, c)) return Triple(page, r, c)
                }
            }
        }
        return Triple(preferredPage + 1, 0, 0)
    }

    private fun packAroundReserved(
        orderedApps: List<AppInfo>,
        pinnedKeys: Set<String>,
        widgets: List<WidgetPlacement>,
        grid: GridDimensions,
    ): List<HomePlacement> {
        val occupied = reservedWidgetCells(widgets, grid).toMutableSet()
        return placeIntoFirstOpenSlots(orderedApps, pinnedKeys, occupied, grid)
    }

    private fun packAppsAndFoldersAroundReserved(
        pinnedApps: List<AppInfo>,
        folders: List<HomeFolder>,
        unpinnedApps: List<AppInfo>,
        pinnedKeys: Set<String>,
        widgets: List<WidgetPlacement>,
        grid: GridDimensions,
    ): Pair<List<HomePlacement>, List<HomeFolder>> {
        val occupied = reservedWidgetCells(widgets, grid).toMutableSet()
        val pinnedPlaced = placeIntoFirstOpenSlots(pinnedApps, pinnedKeys, occupied, grid)
        val placedFolders = folders.map { folder ->
            val slot = firstOpenCell(occupied, grid)
            folder.copy(page = slot.first, row = slot.second, col = slot.third)
        }
        val unpinnedPlaced = placeIntoFirstOpenSlots(unpinnedApps, pinnedKeys, occupied, grid)
        return (pinnedPlaced + unpinnedPlaced) to placedFolders
    }

    private fun firstOpenCell(
        occupied: MutableSet<Triple<Int, Int, Int>>,
        grid: GridDimensions,
    ): Triple<Int, Int, Int> {
        var page = 0
        var row = 0
        var col = 0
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
        return Triple(page, row, col)
    }

    private fun placeIntoFirstOpenSlots(
        apps: List<AppInfo>,
        pinnedKeys: Set<String>,
        occupied: MutableSet<Triple<Int, Int, Int>>,
        grid: GridDimensions,
    ): List<HomePlacement> {
        val placed = mutableListOf<HomePlacement>()
        for (app in apps) {
            val (page, row, col) = firstOpenCell(occupied, grid)
            placed.add(
                HomePlacement(
                    componentKey = app.componentKey,
                    packageName = app.packageName,
                    activityName = app.activityName,
                    label = app.label,
                    page = page,
                    row = row,
                    col = col,
                    isPinned = app.componentKey in pinnedKeys,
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
