package com.tidyhome.launcher.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tidyhome.launcher.data.AppRepository
import com.tidyhome.launcher.data.BundledThemes
import com.tidyhome.launcher.data.BundledWallpaper
import com.tidyhome.launcher.data.BundledWallpapers
import com.tidyhome.launcher.data.LauncherStore
import com.tidyhome.launcher.data.ThemeImportResult
import com.tidyhome.launcher.data.ThemeSerializer
import com.tidyhome.launcher.data.UsageStatsHelper
import com.tidyhome.launcher.domain.GridDimensions
import com.tidyhome.launcher.domain.LayoutOrganizer
import com.tidyhome.launcher.model.AppInfo
import com.tidyhome.launcher.model.LauncherLayoutState
import com.tidyhome.launcher.model.LauncherSettings
import com.tidyhome.launcher.model.LauncherTheme
import com.tidyhome.launcher.model.WidgetPlacement
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class LauncherUiState(
    val isLoading: Boolean = true,
    val installedApps: List<AppInfo> = emptyList(),
    val sortedApps: List<AppInfo> = emptyList(),
    val appsByKey: Map<String, AppInfo> = emptyMap(),
    val mostUsedApps: List<AppInfo> = emptyList(),
    val hasUsageAccess: Boolean = false,
    val layout: LauncherLayoutState = LauncherLayoutState(),
    val settings: LauncherSettings = LauncherSettings(),
    val customThemes: List<LauncherTheme> = emptyList(),
    val isDefaultLauncher: Boolean = false,
    val homeResetSignal: Int = 0,
    val pendingWallpaperOffer: BundledWallpaper? = null,
    val isThemeApplyOffer: Boolean = false,
    val showSystemColorsHint: Boolean = false,
    val canUndoAutoFolder: Boolean = false,
    val dynamicMaterialYouTheme: LauncherTheme? = null,
    val hasCalendarPermission: Boolean = false,
    val todayEvents: List<com.tidyhome.launcher.data.AgendaEvent> = emptyList(),
    val batteryStorage: com.tidyhome.launcher.data.BatteryStorageStatus = com.tidyhome.launcher.data.BatteryStorageStatus(),
    val recentlyInstalledApps: List<AppInfo> = emptyList(),
    val installedIconPacks: List<com.tidyhome.launcher.data.InstalledIconPack> = emptyList(),
    val customIconCount: Int = 0,
) {
    val allThemes: List<LauncherTheme>
        get() {
            val base = BundledThemes.all.map { t ->
                if (t.id == com.tidyhome.launcher.data.MaterialYouGenerator.THEME_ID && dynamicMaterialYouTheme != null) {
                    dynamicMaterialYouTheme
                } else t
            }
            return base + customThemes
        }

    val activeTheme: LauncherTheme
        get() {
            val base = allThemes.firstOrNull { it.id == settings.activeThemeId } ?: BundledThemes.obsidianDark
            val shapeOverride = settings.iconShapeOverride
            val themedOverride = settings.themedIconsOverride
            return if (shapeOverride != null || themedOverride != null) {
                base.copy(
                    icons = base.icons.copy(
                        shape = shapeOverride ?: base.icons.shape,
                        themedIcons = themedOverride ?: base.icons.themedIcons,
                    ),
                )
            } else base
        }

    val effectiveGrid: GridDimensions
        get() = GridDimensions(
            columns = (settings.gridColumnsOverride ?: activeTheme.grid.columns).coerceIn(3, 6),
            rows = (settings.gridRowsOverride ?: activeTheme.grid.rows).coerceIn(3, 8),
            dockCount = (settings.dockIconCountOverride ?: activeTheme.grid.dockIconCount).coerceIn(0, 6),
        )

    val gapCount: Int
        get() = LayoutOrganizer.countEmptyGaps(
            placements = layout.placements,
            grid = effectiveGrid,
            declaredPages = layout.totalPages,
            widgets = layout.widgets,
            folders = layout.folders,
        )
}

sealed class LauncherEvent {
    data class Toast(val message: String) : LauncherEvent()
    data class ShareThemeFile(val file: File, val themeName: String) : LauncherEvent()
    data class ShareBackupFile(val file: File) : LauncherEvent()
    data class DeleteAppWidgetId(val appWidgetId: Int) : LauncherEvent()
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
    private val appRepository = AppRepository(application)
    private val store = LauncherStore(application)
    private val customIconRepo = com.tidyhome.launcher.data.CustomIconRepository(application)
    private var previousLayoutBeforeAutoFolder: LauncherLayoutState? = null

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<LauncherEvent>()
    val events: SharedFlow<LauncherEvent> = _events.asSharedFlow()

    init {
        refreshAll(initialLoad = true)
    }

    fun hasCustomIcon(componentKey: String): Boolean = customIconRepo.hasCustomIcon(componentKey)

    fun importCustomIcon(uri: Uri, app: AppInfo) {
        viewModelScope.launch {
            val result = customIconRepo.importSingleIcon(uri, app.componentKey)
            result.onSuccess {
                appRepository.clearIconCacheForPackage(app.packageName)
                refreshAll()
                _events.emit(LauncherEvent.Toast("Updated icon for ${app.label}"))
            }.onFailure { err ->
                _events.emit(LauncherEvent.Toast(err.message ?: "Could not import icon"))
            }
        }
    }

    fun resetCustomIcon(app: AppInfo) {
        viewModelScope.launch {
            customIconRepo.clearCustomIcon(app.componentKey)
            appRepository.clearIconCacheForPackage(app.packageName)
            refreshAll()
            _events.emit(LauncherEvent.Toast("Reset icon for ${app.label}"))
        }
    }

    fun importZipIconPack(uri: Uri) {
        viewModelScope.launch {
            _events.emit(LauncherEvent.Toast("Importing icon pack…"))
            val result = customIconRepo.importZipIconPack(uri, _uiState.value.installedApps)
            result.onSuccess { count ->
                appRepository.clearAllIconCache()
                refreshAll()
                _events.emit(
                    LauncherEvent.Toast(
                        if (count > 0) "Applied $count custom icons from zip!"
                        else "Zip imported, but no filenames matched your apps. Try renaming files to app names or picking individually.",
                    ),
                )
            }.onFailure { err ->
                _events.emit(LauncherEvent.Toast(err.message ?: "Could not import icon pack zip"))
            }
        }
    }

    fun applyInstalledIconPack(packPackageName: String, packLabel: String) {
        viewModelScope.launch {
            _events.emit(LauncherEvent.Toast("Applying $packLabel…"))
            val result = customIconRepo.applyInstalledIconPack(packPackageName, _uiState.value.installedApps)
            result.onSuccess { count ->
                appRepository.clearAllIconCache()
                refreshAll()
                _events.emit(LauncherEvent.Toast("Applied $count icons from $packLabel"))
            }.onFailure { err ->
                _events.emit(LauncherEvent.Toast(err.message ?: "Could not apply $packLabel"))
            }
        }
    }

    fun resetAllCustomIcons() {
        viewModelScope.launch {
            val count = customIconRepo.clearAllCustomIcons()
            appRepository.clearAllIconCache()
            refreshAll()
            _events.emit(LauncherEvent.Toast("Reset $count custom icon(s)"))
        }
    }

    fun refreshLocalPanel() {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            val hasCal = com.tidyhome.launcher.data.LocalPanelHelper.hasCalendarPermission(ctx)
            val events = withContext(Dispatchers.IO) {
                com.tidyhome.launcher.data.LocalPanelHelper.loadTodayAgenda(ctx)
            }
            val batStorage = withContext(Dispatchers.IO) {
                com.tidyhome.launcher.data.LocalPanelHelper.readBatteryAndStorage(ctx)
            }
            _uiState.update {
                it.copy(
                    hasCalendarPermission = hasCal,
                    todayEvents = events,
                    batteryStorage = batStorage,
                )
            }
        }
    }

    fun updateLocalNote(text: String) {
        val newSettings = _uiState.value.settings.copy(localNoteText = text)
        _uiState.update { it.copy(settings = newSettings) }
        viewModelScope.launch {
            store.saveSettings(newSettings)
        }
    }

    fun onHomeButtonPressed() {
        _uiState.update { it.copy(homeResetSignal = it.homeResetSignal + 1) }
    }

    fun refreshAll(changedPackage: String? = null, initialLoad: Boolean = false) {
        viewModelScope.launch {
            if (changedPackage != null) {
                appRepository.clearIconCacheForPackage(changedPackage)
            }

            val context = getApplication<Application>()
            val settings = if (initialLoad) store.loadSettings() else _uiState.value.settings
            val customThemes = if (initialLoad) store.loadCustomThemes() else _uiState.value.customThemes
            val persistedLayout = if (initialLoad) store.loadLayout() else _uiState.value.layout
            val dynamicMaterialYou = runCatching {
                com.tidyhome.launcher.data.MaterialYouGenerator.generateFromWallpaper(context)
            }.getOrNull()

            val apps = appRepository.loadLaunchableApps()
            val sortedApps = LayoutOrganizer.sortApps(apps, settings.sortMode)
            val appsByKey = apps.associateBy { it.componentKey }
            val hasUsageAccess = UsageStatsHelper.hasUsageAccess(context)
            val mostUsed = if (settings.showMostUsedRow && hasUsageAccess) {
                withContext(Dispatchers.IO) {
                    UsageStatsHelper.getMostUsedApps(context, apps, limit = 4)
                }
            } else emptyList()

            val allThemes = BundledThemes.all.map { t ->
                if (t.id == com.tidyhome.launcher.data.MaterialYouGenerator.THEME_ID && dynamicMaterialYou != null) {
                    dynamicMaterialYou
                } else t
            } + customThemes
            val activeTheme = allThemes.firstOrNull { it.id == settings.activeThemeId } ?: BundledThemes.obsidianDark
            val grid = GridDimensions(
                columns = (settings.gridColumnsOverride ?: activeTheme.grid.columns).coerceIn(3, 6),
                rows = (settings.gridRowsOverride ?: activeTheme.grid.rows).coerceIn(3, 8),
                dockCount = (settings.dockIconCountOverride ?: activeTheme.grid.dockIconCount).coerceIn(0, 6),
            )

            val reconciledLayout = if (persistedLayout == null || (persistedLayout.placements.isEmpty() && persistedLayout.dockItems.isEmpty() && persistedLayout.widgets.isEmpty())) {
                LayoutOrganizer.createInitialLayout(
                    installedApps = apps,
                    grid = grid,
                    keepDockSeparate = settings.keepDockSeparateFromHome,
                )
            } else {
                LayoutOrganizer.reconcile(
                    current = persistedLayout,
                    installedApps = apps,
                    grid = grid,
                    autoCompact = settings.autoCompactOnPackageChange,
                    keepDockSeparate = settings.keepDockSeparateFromHome,
                )
            }

            store.saveLayout(reconciledLayout)
            if (initialLoad) {
                store.saveSettings(settings)
            }

            val hasCal = com.tidyhome.launcher.data.LocalPanelHelper.hasCalendarPermission(context)
            val events = withContext(Dispatchers.IO) {
                com.tidyhome.launcher.data.LocalPanelHelper.loadTodayAgenda(context)
            }
            val batStorage = withContext(Dispatchers.IO) {
                com.tidyhome.launcher.data.LocalPanelHelper.readBatteryAndStorage(context)
            }
            val recentlyInstalled = apps
                .sortedWith(
                    compareByDescending<AppInfo> { it.installTimeMs }
                        .thenBy { it.label.lowercase() },
                )
                .take(4)
            val iconPacks = withContext(Dispatchers.IO) { customIconRepo.listInstalledIconPacks() }
            val customIconsCount = withContext(Dispatchers.IO) { customIconRepo.customIconCount() }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    installedApps = apps,
                    sortedApps = sortedApps,
                    appsByKey = appsByKey,
                    mostUsedApps = mostUsed,
                    hasUsageAccess = hasUsageAccess,
                    layout = reconciledLayout,
                    settings = settings,
                    customThemes = customThemes,
                    dynamicMaterialYouTheme = dynamicMaterialYou,
                    hasCalendarPermission = hasCal,
                    todayEvents = events,
                    batteryStorage = batStorage,
                    recentlyInstalledApps = recentlyInstalled,
                    installedIconPacks = iconPacks,
                    customIconCount = customIconsCount,
                )
            }
        }
    }

    fun setIsDefaultLauncher(isDefault: Boolean) {
        _uiState.update { it.copy(isDefaultLauncher = isDefault) }
    }

    fun launchApp(app: AppInfo) {
        val launched = appRepository.launchApp(app.packageName, app.activityName)
        if (!launched) {
            viewModelScope.launch {
                _events.emit(LauncherEvent.Toast("App is no longer installed. Refreshing…"))
            }
            refreshAll(changedPackage = app.packageName)
        }
    }

    fun openAppInfo(app: AppInfo) {
        appRepository.openAppInfo(app.packageName)
    }

    fun requestUninstall(app: AppInfo) {
        val started = appRepository.requestUninstall(app.packageName)
        if (!started) {
            viewModelScope.launch {
                _events.emit(LauncherEvent.Toast("Opening App Info for ${app.label}"))
            }
        }
    }

    fun isPinnedToDock(app: AppInfo): Boolean =
        _uiState.value.layout.dockItems.any { it.componentKey == app.componentKey }

    fun isPinnedToPage1(app: AppInfo): Boolean =
        app.componentKey in _uiState.value.layout.pinnedHomeKeys

    fun togglePinToPage1(app: AppInfo) {
        viewModelScope.launch {
            val state = _uiState.value
            val (updated, nowPinned) = LayoutOrganizer.togglePinToPage1(
                current = state.layout,
                app = app,
                installedApps = state.installedApps,
                grid = state.effectiveGrid,
                keepDockSeparate = state.settings.keepDockSeparateFromHome,
            )
            store.saveLayout(updated)
            _uiState.update { it.copy(layout = updated) }
            val msg = if (nowPinned) "${app.label}: pinned to top of page 1" else "${app.label}: unpinned"
            _events.emit(LauncherEvent.Toast(msg))
        }
    }

    fun toggleDockPin(app: AppInfo) {
        viewModelScope.launch {
            val state = _uiState.value
            val updated = LayoutOrganizer.toggleDockPin(
                current = state.layout,
                app = app,
                grid = state.effectiveGrid,
                keepDockSeparate = state.settings.keepDockSeparateFromHome,
            )
            store.saveLayout(updated)
            _uiState.update { it.copy(layout = updated) }
            val action = if (updated.dockItems.any { it.componentKey == app.componentKey }) "Pinned to dock" else "Unpinned from dock"
            _events.emit(LauncherEvent.Toast("${app.label}: $action"))
        }
    }

    fun addWidget(widget: WidgetPlacement) {
        viewModelScope.launch {
            val state = _uiState.value
            val updated = LayoutOrganizer.addWidget(
                current = state.layout,
                installedApps = state.installedApps,
                widget = widget,
                grid = state.effectiveGrid,
                keepDockSeparate = state.settings.keepDockSeparateFromHome,
            )
            store.saveLayout(updated)
            _uiState.update { it.copy(layout = updated) }
            _events.emit(LauncherEvent.Toast("Added widget \"${widget.label}\""))
        }
    }

    fun resizeWidget(appWidgetId: Int, newColSpan: Int, newRowSpan: Int) {
        viewModelScope.launch {
            val state = _uiState.value
            val updated = LayoutOrganizer.resizeWidget(
                current = state.layout,
                installedApps = state.installedApps,
                appWidgetId = appWidgetId,
                newColSpan = newColSpan,
                newRowSpan = newRowSpan,
                grid = state.effectiveGrid,
                keepDockSeparate = state.settings.keepDockSeparateFromHome,
            )
            store.saveLayout(updated)
            _uiState.update { it.copy(layout = updated) }
        }
    }

    fun removeWidget(appWidgetId: Int) {
        viewModelScope.launch {
            val state = _uiState.value
            val updated = LayoutOrganizer.removeWidget(
                current = state.layout,
                installedApps = state.installedApps,
                appWidgetId = appWidgetId,
                grid = state.effectiveGrid,
                keepDockSeparate = state.settings.keepDockSeparateFromHome,
            )
            store.saveLayout(updated)
            _uiState.update { it.copy(layout = updated) }
            _events.emit(LauncherEvent.DeleteAppWidgetId(appWidgetId))
            _events.emit(LauncherEvent.Toast("Widget removed"))
        }
    }

    fun sortAndCompact() {
        viewModelScope.launch {
            val state = _uiState.value
            val mode = state.settings.sortMode
            val result = LayoutOrganizer.sortAndCompact(
                current = state.layout,
                installedApps = state.installedApps,
                grid = state.effectiveGrid,
                keepDockSeparate = state.settings.keepDockSeparateFromHome,
                sortMode = mode,
            )
            store.saveLayout(result.state)
            _uiState.update {
                it.copy(
                    layout = result.state,
                    sortedApps = LayoutOrganizer.sortApps(state.installedApps, mode),
                )
            }

            val summary = buildString {
                append("Sorted by ${mode.shortLabel} · ")
                append("${result.pagesAfter} page")
                if (result.pagesAfter != 1) append("s")
                if (result.state.pinnedHomeKeys.isNotEmpty()) {
                    append(" · ${result.state.pinnedHomeKeys.size} pinned kept")
                }
                if (result.emptyGapsClosed > 0) {
                    append(" · closed ${result.emptyGapsClosed} gap")
                    if (result.emptyGapsClosed != 1) append("s")
                }
                if (result.removedDeadCount > 0) {
                    append(" · pruned ${result.removedDeadCount} dead")
                }
            }
            _events.emit(LauncherEvent.Toast(summary))
        }
    }

    fun applyTheme(theme: LauncherTheme) {
        viewModelScope.launch {
            val current = _uiState.value
            val newSettings = current.settings.copy(
                activeThemeId = theme.id,
                iconShapeOverride = null,
            )
            val newGrid = GridDimensions(
                columns = (newSettings.gridColumnsOverride ?: theme.grid.columns).coerceIn(3, 6),
                rows = (newSettings.gridRowsOverride ?: theme.grid.rows).coerceIn(3, 8),
                dockCount = (newSettings.dockIconCountOverride ?: theme.grid.dockIconCount).coerceIn(0, 6),
            )
            val reconciled = LayoutOrganizer.reconcile(
                current = current.layout,
                installedApps = current.installedApps,
                grid = newGrid,
                autoCompact = newSettings.autoCompactOnPackageChange,
                keepDockSeparate = newSettings.keepDockSeparateFromHome,
            )
            store.saveSettings(newSettings)
            store.saveLayout(reconciled)

            // Offer, don't force: never silently overwrite the user's current wallpaper
            val recommended = BundledWallpapers.byId(theme.wallpaper.recommendedWallpaperId)
            val offer = if (recommended != null && recommended.id != current.settings.selectedBundledWallpaperId) {
                recommended
            } else null

            _uiState.update {
                it.copy(
                    settings = newSettings,
                    layout = reconciled,
                    pendingWallpaperOffer = offer,
                    isThemeApplyOffer = offer != null,
                )
            }
            _events.emit(LauncherEvent.Toast("Applied ${theme.name}"))
        }
    }

    fun offerBundledWallpaper(wallpaperId: String?) {
        if (wallpaperId == null) {
            selectBundledWallpaper(null)
            return
        }
        val wp = BundledWallpapers.byId(wallpaperId) ?: return
        _uiState.update { it.copy(pendingWallpaperOffer = wp, isThemeApplyOffer = false) }
    }

    fun acceptWallpaperOffer(applyHome: Boolean = true, applyLock: Boolean = false) {
        val offer = _uiState.value.pendingWallpaperOffer ?: return
        _uiState.update { it.copy(pendingWallpaperOffer = null, isThemeApplyOffer = false) }
        viewModelScope.launch {
            var sysHomeOk = true
            var lockOk = true
            if (applyHome) {
                val newSettings = _uiState.value.settings.copy(selectedBundledWallpaperId = offer.id)
                store.saveSettings(newSettings)
                _uiState.update { it.copy(settings = newSettings, showSystemColorsHint = true) }
                sysHomeOk = withContext(Dispatchers.IO) {
                    runCatching {
                        val wm = android.app.WallpaperManager.getInstance(getApplication())
                        wm.setResource(offer.drawableRes, android.app.WallpaperManager.FLAG_SYSTEM)
                        true
                    }.getOrDefault(false)
                }
            }
            if (applyLock) {
                lockOk = withContext(Dispatchers.IO) {
                    runCatching {
                        val wm = android.app.WallpaperManager.getInstance(getApplication())
                        wm.setResource(offer.drawableRes, android.app.WallpaperManager.FLAG_LOCK)
                        true
                    }.getOrDefault(false)
                }
                _uiState.update { it.copy(showSystemColorsHint = true) }
            }
            val msg = when {
                applyHome && applyLock && sysHomeOk && lockOk -> "Applied \"${offer.name}\" to Home & Lock screen"
                applyHome && applyLock -> "Applied \"${offer.name}\" (check Wallpaper & style if system didn't update)"
                applyLock && lockOk -> "Applied \"${offer.name}\" to Lock screen"
                applyLock -> "Could not update Lock screen wallpaper"
                else -> "Applied \"${offer.name}\" to Home"
            }
            _events.emit(LauncherEvent.Toast(msg))
        }
    }

    fun dismissSystemColorsHint() {
        _uiState.update { it.copy(showSystemColorsHint = false) }
    }

    fun declineWallpaperOffer() {
        _uiState.update { it.copy(pendingWallpaperOffer = null, isThemeApplyOffer = false) }
        viewModelScope.launch {
            _events.emit(LauncherEvent.Toast("Kept your current wallpaper"))
        }
    }

    fun selectBundledWallpaper(wallpaperId: String?) {
        viewModelScope.launch {
            val newSettings = _uiState.value.settings.copy(selectedBundledWallpaperId = wallpaperId)
            store.saveSettings(newSettings)
            _uiState.update { it.copy(settings = newSettings, pendingWallpaperOffer = null) }
            val name = BundledWallpapers.byId(wallpaperId)?.name ?: "System wallpaper"
            _events.emit(LauncherEvent.Toast("Background: $name"))
        }
    }

    fun updateSettings(newSettings: LauncherSettings) {
        viewModelScope.launch {
            val current = _uiState.value
            val context = getApplication<Application>()
            val theme = current.activeTheme
            val newGrid = GridDimensions(
                columns = (newSettings.gridColumnsOverride ?: theme.grid.columns).coerceIn(3, 6),
                rows = (newSettings.gridRowsOverride ?: theme.grid.rows).coerceIn(3, 8),
                dockCount = (newSettings.dockIconCountOverride ?: theme.grid.dockIconCount).coerceIn(0, 6),
            )
            val sortChanged = newSettings.sortMode != current.settings.sortMode
            val reconciled = if (sortChanged) {
                LayoutOrganizer.sortAndCompact(
                    current = current.layout,
                    installedApps = current.installedApps,
                    grid = newGrid,
                    keepDockSeparate = newSettings.keepDockSeparateFromHome,
                    sortMode = newSettings.sortMode,
                ).state
            } else {
                LayoutOrganizer.reconcile(
                    current = current.layout,
                    installedApps = current.installedApps,
                    grid = newGrid,
                    autoCompact = newSettings.autoCompactOnPackageChange,
                    keepDockSeparate = newSettings.keepDockSeparateFromHome,
                )
            }
            val sortedApps = LayoutOrganizer.sortApps(current.installedApps, newSettings.sortMode)
            val hasUsageAccess = UsageStatsHelper.hasUsageAccess(context)
            val mostUsed = if (newSettings.showMostUsedRow && hasUsageAccess) {
                withContext(Dispatchers.IO) {
                    UsageStatsHelper.getMostUsedApps(context, current.installedApps, limit = 4)
                }
            } else emptyList()

            store.saveSettings(newSettings)
            store.saveLayout(reconciled)
            _uiState.update {
                it.copy(
                    settings = newSettings,
                    layout = reconciled,
                    sortedApps = sortedApps,
                    hasUsageAccess = hasUsageAccess,
                    mostUsedApps = mostUsed,
                )
            }
        }
    }

    fun dismissDefaultBanner() {
        updateSettings(_uiState.value.settings.copy(defaultLauncherBannerDismissed = true))
    }

    fun exportTheme(theme: LauncherTheme) {
        viewModelScope.launch {
            val file = store.writeShareableThemeFile(theme)
            _events.emit(LauncherEvent.ShareThemeFile(file, theme.name))
        }
    }

    fun importThemeFromUri(uri: Uri) {
        viewModelScope.launch {
            val raw = withContext(Dispatchers.IO) {
                runCatching {
                    getApplication<Application>().contentResolver.openInputStream(uri)
                        ?.bufferedReader()
                        ?.use { it.readText() }
                        .orEmpty()
                }.getOrDefault("")
            }
            when (val result = ThemeSerializer.decodeAndValidate(raw)) {
                is ThemeImportResult.Failure -> {
                    _events.emit(LauncherEvent.Toast(result.reason))
                }
                is ThemeImportResult.Success -> {
                    val imported = result.theme.let { candidate ->
                        if (BundledThemes.byId(candidate.id) != null) {
                            candidate.copy(id = "${candidate.id}-imported-${System.currentTimeMillis() % 10000}")
                        } else candidate
                    }
                    store.saveCustomTheme(imported)
                    val updatedList = store.loadCustomThemes()
                    _uiState.update { it.copy(customThemes = updatedList) }
                    _events.emit(LauncherEvent.Toast("Imported theme \"${imported.name}\""))
                }
            }
        }
    }

    fun deleteCustomTheme(theme: LauncherTheme) {
        viewModelScope.launch {
            store.deleteCustomTheme(theme.id)
            val updatedList = store.loadCustomThemes()
            val fallbackSettings = if (_uiState.value.settings.activeThemeId == theme.id) {
                _uiState.value.settings.copy(activeThemeId = BundledThemes.obsidianDark.id)
                    .also { store.saveSettings(it) }
            } else {
                _uiState.value.settings
            }
            _uiState.update { it.copy(customThemes = updatedList, settings = fallbackSettings) }
            _events.emit(LauncherEvent.Toast("Deleted \"${theme.name}\""))
        }
    }

    fun saveCustomTheme(theme: LauncherTheme) {
        viewModelScope.launch {
            val safeCopy = if (BundledThemes.byId(theme.id) != null) {
                theme.copy(id = "custom-${System.currentTimeMillis() % 100000}")
            } else theme
            store.saveCustomTheme(safeCopy)
            val updatedList = store.loadCustomThemes()
            val newSettings = _uiState.value.settings.copy(activeThemeId = safeCopy.id)
            store.saveSettings(newSettings)
            _uiState.update { it.copy(customThemes = updatedList, settings = newSettings) }
            _events.emit(LauncherEvent.Toast("Saved & applied \"${safeCopy.name}\""))
        }
    }

    fun autoFolderByCategory() {
        viewModelScope.launch {
            val state = _uiState.value
            previousLayoutBeforeAutoFolder = state.layout
            val updated = LayoutOrganizer.autoFolderByCategory(
                current = state.layout,
                installedApps = state.installedApps,
                grid = state.effectiveGrid,
                keepDockSeparate = state.settings.keepDockSeparateFromHome,
            )
            store.saveLayout(updated)
            _uiState.update { it.copy(layout = updated, canUndoAutoFolder = true) }
            _events.emit(LauncherEvent.Toast("Grouped into ${updated.folders.size} folder(s) · Undo available in Settings"))
        }
    }

    fun undoAutoFolder() {
        viewModelScope.launch {
            val prev = previousLayoutBeforeAutoFolder
            val state = _uiState.value
            val restored = if (prev != null) {
                LayoutOrganizer.reconcile(
                    current = prev,
                    installedApps = state.installedApps,
                    grid = state.effectiveGrid,
                    autoCompact = state.settings.autoCompactOnPackageChange,
                    keepDockSeparate = state.settings.keepDockSeparateFromHome,
                )
            } else {
                LayoutOrganizer.ungroupAllFolders(
                    current = state.layout,
                    installedApps = state.installedApps,
                    grid = state.effectiveGrid,
                    keepDockSeparate = state.settings.keepDockSeparateFromHome,
                )
            }
            previousLayoutBeforeAutoFolder = null
            store.saveLayout(restored)
            _uiState.update { it.copy(layout = restored, canUndoAutoFolder = false) }
            _events.emit(LauncherEvent.Toast("Undid auto-folders"))
        }
    }

    fun renameFolder(folderId: String, newName: String) {
        viewModelScope.launch {
            val updated = LayoutOrganizer.renameFolder(_uiState.value.layout, folderId, newName)
            store.saveLayout(updated)
            _uiState.update { it.copy(layout = updated) }
        }
    }

    fun removeAppFromFolder(folderId: String, componentKey: String) {
        viewModelScope.launch {
            val state = _uiState.value
            val updated = LayoutOrganizer.removeAppFromFolder(
                current = state.layout,
                installedApps = state.installedApps,
                folderId = folderId,
                componentKey = componentKey,
                grid = state.effectiveGrid,
                keepDockSeparate = state.settings.keepDockSeparateFromHome,
            )
            store.saveLayout(updated)
            _uiState.update { it.copy(layout = updated) }
            _events.emit(LauncherEvent.Toast("Removed app from folder"))
        }
    }

    fun mergeFolders(sourceFolderId: String, targetFolderId: String) {
        viewModelScope.launch {
            val state = _uiState.value
            val updated = LayoutOrganizer.mergeFolders(
                current = state.layout,
                installedApps = state.installedApps,
                sourceFolderId = sourceFolderId,
                targetFolderId = targetFolderId,
                grid = state.effectiveGrid,
                keepDockSeparate = state.settings.keepDockSeparateFromHome,
            )
            store.saveLayout(updated)
            _uiState.update { it.copy(layout = updated) }
            _events.emit(LauncherEvent.Toast("Folders merged"))
        }
    }

    fun splitFolder(folderId: String) {
        viewModelScope.launch {
            val state = _uiState.value
            val updated = LayoutOrganizer.splitFolder(
                current = state.layout,
                installedApps = state.installedApps,
                folderId = folderId,
                grid = state.effectiveGrid,
                keepDockSeparate = state.settings.keepDockSeparateFromHome,
            )
            store.saveLayout(updated)
            _uiState.update { it.copy(layout = updated) }
            _events.emit(LauncherEvent.Toast("Folder ungrouped"))
        }
    }

    fun setContextOverride(override: com.tidyhome.launcher.model.DayContext?) {
        val current = _uiState.value.settings
        updateSettings(current.copy(contextConfig = current.contextConfig.copy(manualOverride = override)))
    }

    fun exportFullBackup() {
        viewModelScope.launch {
            val state = _uiState.value
            val bundle = com.tidyhome.launcher.model.LauncherBackupBundle(
                exportedAtEpochMs = System.currentTimeMillis(),
                layout = state.layout,
                settings = state.settings,
                activeThemeSnapshot = state.activeTheme,
                customThemes = state.customThemes,
            )
            val file = store.writeShareableBackupFile(bundle)
            _events.emit(LauncherEvent.ShareBackupFile(file))
        }
    }

    fun importFullBackupFromUri(uri: Uri) {
        viewModelScope.launch {
            val raw = withContext(Dispatchers.IO) {
                runCatching {
                    getApplication<Application>().contentResolver.openInputStream(uri)
                        ?.bufferedReader()
                        ?.use { it.readText() }
                        .orEmpty()
                }.getOrDefault("")
            }
            val state = _uiState.value
            when (
                val result = com.tidyhome.launcher.data.LayoutBackupSerializer.decodeAndRestore(
                    rawJson = raw,
                    installedApps = state.installedApps,
                    grid = state.effectiveGrid,
                )
            ) {
                is com.tidyhome.launcher.data.BackupImportResult.Failure -> {
                    _events.emit(LauncherEvent.Toast(result.reason))
                }
                is com.tidyhome.launcher.data.BackupImportResult.Success -> {
                    // Restore custom themes from backup
                    result.bundle.customThemes.forEach { store.saveCustomTheme(it) }
                    if (BundledThemes.byId(result.bundle.activeThemeSnapshot.id) == null) {
                        store.saveCustomTheme(result.bundle.activeThemeSnapshot)
                    }
                    store.saveSettings(result.bundle.settings)
                    store.saveLayout(result.restoredLayout)
                    val refreshedCustom = store.loadCustomThemes()
                    _uiState.update {
                        it.copy(
                            layout = result.restoredLayout,
                            settings = result.bundle.settings,
                            customThemes = refreshedCustom,
                        )
                    }
                    val msg = if (result.skippedMissingCount > 0) {
                        "Restored backup · skipped ${result.skippedMissingCount} missing app(s)"
                    } else {
                        "Restored full backup cleanly"
                    }
                    _events.emit(LauncherEvent.Toast(msg))
                }
            }
        }
    }
}
