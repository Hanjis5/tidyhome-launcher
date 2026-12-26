package com.tidyhome.launcher.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tidyhome.launcher.data.AppRepository
import com.tidyhome.launcher.data.BundledThemes
import com.tidyhome.launcher.data.LauncherStore
import com.tidyhome.launcher.data.ThemeImportResult
import com.tidyhome.launcher.data.ThemeSerializer
import com.tidyhome.launcher.domain.GridDimensions
import com.tidyhome.launcher.domain.LayoutOrganizer
import com.tidyhome.launcher.model.AppInfo
import com.tidyhome.launcher.model.LauncherLayoutState
import com.tidyhome.launcher.model.LauncherSettings
import com.tidyhome.launcher.model.LauncherTheme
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
    val layout: LauncherLayoutState = LauncherLayoutState(),
    val settings: LauncherSettings = LauncherSettings(),
    val customThemes: List<LauncherTheme> = emptyList(),
    val isDefaultLauncher: Boolean = false,
) {
    val allThemes: List<LauncherTheme>
        get() = BundledThemes.all + customThemes

    val activeTheme: LauncherTheme
        get() = allThemes.firstOrNull { it.id == settings.activeThemeId } ?: BundledThemes.obsidianDark

    val effectiveGrid: GridDimensions
        get() = GridDimensions(
            columns = (settings.gridColumnsOverride ?: activeTheme.grid.columns).coerceIn(3, 6),
            rows = (settings.gridRowsOverride ?: activeTheme.grid.rows).coerceIn(3, 8),
            dockCount = (settings.dockIconCountOverride ?: activeTheme.grid.dockIconCount).coerceIn(0, 6),
        )

    val gapCount: Int
        get() = LayoutOrganizer.countEmptyGaps(layout.placements, effectiveGrid, layout.totalPages)
}

sealed class LauncherEvent {
    data class Toast(val message: String) : LauncherEvent()
    data class ShareThemeFile(val file: File, val themeName: String) : LauncherEvent()
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
    private val appRepository = AppRepository(application)
    private val store = LauncherStore(application)

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<LauncherEvent>()
    val events: SharedFlow<LauncherEvent> = _events.asSharedFlow()

    init {
        refreshAll(initialLoad = true)
    }

    fun refreshAll(changedPackage: String? = null, initialLoad: Boolean = false) {
        viewModelScope.launch {
            if (changedPackage != null) {
                appRepository.clearIconCacheForPackage(changedPackage)
            }

            val settings = if (initialLoad) store.loadSettings() else _uiState.value.settings
            val customThemes = if (initialLoad) store.loadCustomThemes() else _uiState.value.customThemes
            val persistedLayout = if (initialLoad) store.loadLayout() else _uiState.value.layout

            val apps = appRepository.loadLaunchableApps()
            val sortedApps = LayoutOrganizer.sortAppsAlphabetically(apps)
            val appsByKey = apps.associateBy { it.componentKey }

            val allThemes = BundledThemes.all + customThemes
            val activeTheme = allThemes.firstOrNull { it.id == settings.activeThemeId } ?: BundledThemes.obsidianDark
            val grid = GridDimensions(
                columns = (settings.gridColumnsOverride ?: activeTheme.grid.columns).coerceIn(3, 6),
                rows = (settings.gridRowsOverride ?: activeTheme.grid.rows).coerceIn(3, 8),
                dockCount = (settings.dockIconCountOverride ?: activeTheme.grid.dockIconCount).coerceIn(0, 6),
            )

            val reconciledLayout = if (persistedLayout == null || (persistedLayout.placements.isEmpty() && persistedLayout.dockItems.isEmpty())) {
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

            _uiState.update {
                it.copy(
                    isLoading = false,
                    installedApps = apps,
                    sortedApps = sortedApps,
                    appsByKey = appsByKey,
                    layout = reconciledLayout,
                    settings = settings,
                    customThemes = customThemes,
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
        appRepository.requestUninstall(app.packageName)
    }

    fun isPinnedToDock(app: AppInfo): Boolean =
        _uiState.value.layout.dockItems.any { it.componentKey == app.componentKey }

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

    fun sortAndCompact() {
        viewModelScope.launch {
            val state = _uiState.value
            val result = LayoutOrganizer.sortAndCompact(
                current = state.layout,
                installedApps = state.installedApps,
                grid = state.effectiveGrid,
                keepDockSeparate = state.settings.keepDockSeparateFromHome,
            )
            store.saveLayout(result.state)
            _uiState.update { it.copy(layout = result.state) }

            val summary = buildString {
                append("Sorted A–Z · ")
                append("${result.pagesAfter} page")
                if (result.pagesAfter != 1) append("s")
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
            val newSettings = current.settings.copy(activeThemeId = theme.id)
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
            _uiState.update { it.copy(settings = newSettings, layout = reconciled) }
            _events.emit(LauncherEvent.Toast("Applied ${theme.name}"))
        }
    }

    fun updateSettings(newSettings: LauncherSettings) {
        viewModelScope.launch {
            val current = _uiState.value
            val theme = current.activeTheme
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
            _uiState.update { it.copy(settings = newSettings, layout = reconciled) }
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
}
