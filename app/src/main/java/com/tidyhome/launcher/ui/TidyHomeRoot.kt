package com.tidyhome.launcher.ui

import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tidyhome.launcher.data.BundledThemes
import com.tidyhome.launcher.model.AppInfo
import com.tidyhome.launcher.model.WidgetPlacement
import com.tidyhome.launcher.ui.components.WidgetPickerDialog
import com.tidyhome.launcher.ui.components.WidgetProviderOption
import com.tidyhome.launcher.ui.screens.AppDrawerSheet
import com.tidyhome.launcher.ui.screens.HomeScreen
import com.tidyhome.launcher.ui.screens.SettingsSheet
import com.tidyhome.launcher.ui.screens.ThemeGalleryScreen
import com.tidyhome.launcher.ui.theme.TidyHomeTheme

private enum class OverlayScreen {
    NONE,
    DRAWER,
    THEMES,
    SETTINGS,
}

@Composable
fun TidyHomeRoot(
    viewModel: LauncherViewModel,
    widgetProviders: List<AppWidgetProviderInfo>,
    widgetViewFactory: (WidgetPlacement) -> AppWidgetHostView?,
    onBindWidgetRequested: (option: WidgetProviderOption, page: Int, row: Int, col: Int) -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onRequestUsageAccess: () -> Unit,
    onImportThemeClick: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var overlay by remember { mutableStateOf(OverlayScreen.NONE) }
    var selectedAppForMenu by remember { mutableStateOf<AppInfo?>(null) }
    var selectedWidgetForMenu by remember { mutableStateOf<WidgetPlacement?>(null) }
    var widgetPickerTarget by remember { mutableStateOf<Triple<Int, Int, Int>?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    val bundledIds = remember { BundledThemes.all.map { it.id }.toSet() }

    // Home button fix: close drawer, galleries, settings, and dialogs whenever Home is pressed
    LaunchedEffect(state.homeResetSignal) {
        if (state.homeResetSignal > 0) {
            overlay = OverlayScreen.NONE
            selectedAppForMenu = null
            selectedWidgetForMenu = null
            widgetPickerTarget = null
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is LauncherEvent.Toast -> snackbarHostState.showSnackbar(event.message)
                is LauncherEvent.ShareThemeFile,
                is LauncherEvent.DeleteAppWidgetId,
                -> Unit // Handled by MainActivity
            }
        }
    }

    BackHandler(enabled = overlay != OverlayScreen.NONE || widgetPickerTarget != null) {
        when {
            widgetPickerTarget != null -> widgetPickerTarget = null
            else -> overlay = OverlayScreen.NONE
        }
    }

    TidyHomeTheme(theme = state.activeTheme) {
        Box(modifier = Modifier.fillMaxSize()) {
            HomeScreen(
                theme = state.activeTheme,
                layout = state.layout,
                grid = state.effectiveGrid,
                appsByKey = state.appsByKey,
                isDefaultLauncher = state.isDefaultLauncher,
                showDefaultBanner = !state.settings.defaultLauncherBannerDismissed,
                showActionBar = state.settings.showHomeActionBar,
                gapCount = state.gapCount,
                homeResetSignal = state.homeResetSignal,
                selectedBundledWallpaperId = state.settings.selectedBundledWallpaperId,
                allAppsForSearch = state.sortedApps,
                mostUsedApps = state.mostUsedApps,
                widgetViewFactory = widgetViewFactory,
                onAppClick = { viewModel.launchApp(it) },
                onAppLongClick = { selectedAppForMenu = it },
                onEmptyCellLongClick = { page, row, col ->
                    widgetPickerTarget = Triple(page, row, col)
                },
                onWidgetManageClick = { selectedWidgetForMenu = it },
                onOpenDrawer = { overlay = OverlayScreen.DRAWER },
                onSortAndCompact = { viewModel.sortAndCompact() },
                onOpenThemes = { overlay = OverlayScreen.THEMES },
                onOpenSettings = { overlay = OverlayScreen.SETTINGS },
                onRequestDefaultLauncher = onRequestDefaultLauncher,
                onDismissDefaultBanner = { viewModel.dismissDefaultBanner() },
            )

            AnimatedVisibility(
                visible = overlay == OverlayScreen.DRAWER,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
            ) {
                AppDrawerSheet(
                    theme = state.activeTheme,
                    sortedApps = state.sortedApps,
                    grid = state.effectiveGrid,
                    onAppClick = {
                        viewModel.launchApp(it)
                        overlay = OverlayScreen.NONE
                    },
                    onAppLongClick = { selectedAppForMenu = it },
                    onDismiss = { overlay = OverlayScreen.NONE },
                )
            }

            AnimatedVisibility(
                visible = overlay == OverlayScreen.THEMES,
                enter = fadeIn() + slideInVertically { it / 6 },
                exit = fadeOut() + slideOutVertically { it / 6 },
            ) {
                ThemeGalleryScreen(
                    activeTheme = state.activeTheme,
                    allThemes = state.allThemes,
                    bundledIds = bundledIds,
                    sampleApps = state.sortedApps,
                    selectedBundledWallpaperId = state.settings.selectedBundledWallpaperId,
                    onSelectBundledWallpaper = { viewModel.selectBundledWallpaper(it) },
                    onApplyTheme = { viewModel.applyTheme(it) },
                    onExportTheme = { viewModel.exportTheme(it) },
                    onImportThemeClick = onImportThemeClick,
                    onDeleteCustomTheme = { viewModel.deleteCustomTheme(it) },
                    onDismiss = { overlay = OverlayScreen.NONE },
                )
            }

            state.pendingWallpaperOffer?.let { offeredWallpaper ->
                com.tidyhome.launcher.ui.components.WallpaperOfferDialog(
                    theme = state.activeTheme,
                    wallpaper = offeredWallpaper,
                    onAccept = { viewModel.acceptWallpaperOffer() },
                    onDecline = { viewModel.declineWallpaperOffer() },
                )
            }

            AnimatedVisibility(
                visible = overlay == OverlayScreen.SETTINGS,
                enter = fadeIn() + slideInVertically { it / 6 },
                exit = fadeOut() + slideOutVertically { it / 6 },
            ) {
                SettingsSheet(
                    theme = state.activeTheme,
                    settings = state.settings,
                    grid = state.effectiveGrid,
                    isDefaultLauncher = state.isDefaultLauncher,
                    hasUsageAccess = state.hasUsageAccess,
                    pinnedCount = state.layout.pinnedHomeKeys.size,
                    widgetCount = state.layout.widgets.size,
                    appCount = state.installedApps.size,
                    pageCount = state.layout.totalPages,
                    gapCount = state.gapCount,
                    onRequestDefaultLauncher = onRequestDefaultLauncher,
                    onRequestUsageAccess = onRequestUsageAccess,
                    onUpdateSettings = { viewModel.updateSettings(it) },
                    onSortAndCompact = { viewModel.sortAndCompact() },
                    onOpenWidgetPicker = { widgetPickerTarget = Triple(0, 0, 0) },
                    onOpenThemes = { overlay = OverlayScreen.THEMES },
                    onDismiss = { overlay = OverlayScreen.NONE },
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 104.dp, start = 16.dp, end = 16.dp),
            )

            // Widget Picker Dialog
            widgetPickerTarget?.let { (page, row, col) ->
                WidgetPickerDialog(
                    theme = state.activeTheme,
                    providers = widgetProviders,
                    maxColumns = state.effectiveGrid.columns,
                    maxRows = state.effectiveGrid.rows,
                    onPickWidget = { option ->
                        widgetPickerTarget = null
                        onBindWidgetRequested(option, page, row, col)
                    },
                    onDismiss = { widgetPickerTarget = null },
                )
            }

            // Widget Resize / Remove Dialog
            selectedWidgetForMenu?.let { widget ->
                val grid = state.effectiveGrid
                AlertDialog(
                    onDismissRequest = { selectedWidgetForMenu = null },
                    title = { Text(widget.label) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Size: ${widget.colSpan}×${widget.rowSpan} (page ${widget.page + 1})")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val next = (widget.colSpan - 1).coerceAtLeast(1)
                                        viewModel.resizeWidget(widget.appWidgetId, next, widget.rowSpan)
                                        selectedWidgetForMenu = widget.copy(colSpan = next)
                                    },
                                    modifier = Modifier.weight(1f),
                                ) { Text("Width −") }
                                OutlinedButton(
                                    onClick = {
                                        val next = (widget.colSpan + 1).coerceAtMost(grid.columns)
                                        viewModel.resizeWidget(widget.appWidgetId, next, widget.rowSpan)
                                        selectedWidgetForMenu = widget.copy(colSpan = next)
                                    },
                                    modifier = Modifier.weight(1f),
                                ) { Text("Width +") }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val next = (widget.rowSpan - 1).coerceAtLeast(1)
                                        viewModel.resizeWidget(widget.appWidgetId, widget.colSpan, next)
                                        selectedWidgetForMenu = widget.copy(rowSpan = next)
                                    },
                                    modifier = Modifier.weight(1f),
                                ) { Text("Height −") }
                                OutlinedButton(
                                    onClick = {
                                        val next = (widget.rowSpan + 1).coerceAtMost(grid.rows)
                                        viewModel.resizeWidget(widget.appWidgetId, widget.colSpan, next)
                                        selectedWidgetForMenu = widget.copy(rowSpan = next)
                                    },
                                    modifier = Modifier.weight(1f),
                                ) { Text("Height +") }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { selectedWidgetForMenu = null }) {
                            Text("Done")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                viewModel.removeWidget(widget.appWidgetId)
                                selectedWidgetForMenu = null
                            },
                        ) {
                            Text("Remove")
                        }
                    },
                )
            }

            // Long-press app action dialog
            selectedAppForMenu?.let { app ->
                val pinnedDock = viewModel.isPinnedToDock(app)
                val pinnedHome = viewModel.isPinnedToPage1(app)
                AlertDialog(
                    onDismissRequest = { selectedAppForMenu = null },
                    title = { Text(app.label) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(app.packageName)
                            Spacer(modifier = Modifier.height(6.dp))
                            TextButton(
                                onClick = {
                                    viewModel.togglePinToPage1(app)
                                    selectedAppForMenu = null
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(if (pinnedHome) "Unpin from page 1" else "Pin to page 1")
                            }
                            TextButton(
                                onClick = {
                                    viewModel.toggleDockPin(app)
                                    selectedAppForMenu = null
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(if (pinnedDock) "Unpin from dock" else "Pin to dock")
                            }
                            TextButton(
                                onClick = {
                                    viewModel.openAppInfo(app)
                                    selectedAppForMenu = null
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("App Info")
                            }
                            TextButton(
                                onClick = {
                                    viewModel.requestUninstall(app)
                                    selectedAppForMenu = null
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Uninstall")
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { selectedAppForMenu = null }) {
                            Text("Close")
                        }
                    },
                )
            }
        }
    }
}
