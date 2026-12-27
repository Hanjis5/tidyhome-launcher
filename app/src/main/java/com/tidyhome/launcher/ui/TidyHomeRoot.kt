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
import com.tidyhome.launcher.model.HomeFolder
import com.tidyhome.launcher.model.WidgetPlacement
import com.tidyhome.launcher.ui.components.FolderDialog
import com.tidyhome.launcher.ui.components.WallpaperOfferDialog
import com.tidyhome.launcher.ui.components.WidgetPickerDialog
import com.tidyhome.launcher.ui.components.WidgetProviderOption
import com.tidyhome.launcher.ui.screens.AppDrawerSheet
import com.tidyhome.launcher.ui.screens.HomeScreen
import com.tidyhome.launcher.ui.screens.SettingsSheet
import com.tidyhome.launcher.ui.screens.ThemeCreatorScreen
import com.tidyhome.launcher.ui.screens.ThemeGalleryScreen
import com.tidyhome.launcher.ui.theme.TidyHomeTheme
import java.time.LocalTime

private enum class OverlayScreen {
    NONE,
    DRAWER,
    THEMES,
    THEME_CREATOR,
    SETTINGS,
}

@Composable
fun TidyHomeRoot(
    viewModel: LauncherViewModel,
    widgetProviders: List<AppWidgetProviderInfo>,
    widgetViewFactory: (WidgetPlacement) -> AppWidgetHostView?,
    isScreenActive: Boolean = true,
    onBindWidgetRequested: (option: WidgetProviderOption, page: Int, row: Int, col: Int) -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onRequestUsageAccess: () -> Unit,
    onRequestAccessibilitySettings: () -> Unit = {},
    onDoubleTapLock: () -> Unit = {},
    onSwipeDownNotifications: () -> Unit = {},
    onWebSearch: (String) -> Unit = {},
    onImportThemeClick: () -> Unit,
    onImportBackupClick: () -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current
    val view = androidx.compose.ui.platform.LocalView.current
    val activeTheme = state.activeTheme
    androidx.compose.runtime.SideEffect {
        val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
        val bgArgb = com.tidyhome.launcher.data.NotificationThemeHelper.parseAccentArgb(activeTheme.colors.backgroundHex)
        val primaryArgb = com.tidyhome.launcher.data.NotificationThemeHelper.parseAccentArgb(activeTheme.colors.primaryHex)
        val surfaceArgb = com.tidyhome.launcher.data.NotificationThemeHelper.parseAccentArgb(activeTheme.colors.surfaceHex)
        val statusBarArgb = androidx.core.graphics.ColorUtils.blendARGB(bgArgb, primaryArgb, 0.14f)
        val navBarArgb = androidx.core.graphics.ColorUtils.blendARGB(bgArgb, surfaceArgb, 0.35f)
        @Suppress("DEPRECATION")
        window.statusBarColor = statusBarArgb
        @Suppress("DEPRECATION")
        window.navigationBarColor = navBarArgb
        val controller = androidx.core.view.WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !activeTheme.isDark
        controller.isAppearanceLightNavigationBars = !activeTheme.isDark
    }
    var overlay by remember { mutableStateOf(OverlayScreen.NONE) }
    var selectedAppForMenu by remember { mutableStateOf<AppInfo?>(null) }
    var selectedFolder by remember { mutableStateOf<HomeFolder?>(null) }
    var selectedWidgetForMenu by remember { mutableStateOf<WidgetPlacement?>(null) }
    var widgetPickerTarget by remember { mutableStateOf<Triple<Int, Int, Int>?>(null) }
    val calendarPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission(),
    ) { _ ->
        viewModel.refreshLocalPanel()
    }
    var pendingIconTargetApp by remember { mutableStateOf<AppInfo?>(null) }
    val singleIconPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument(),
    ) { uri ->
        val target = pendingIconTargetApp
        pendingIconTargetApp = null
        if (uri != null && target != null) {
            viewModel.importCustomIcon(uri, target)
        }
    }
    val zipIconPackPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.importZipIconPack(uri)
        }
    }
    val snackbarHostState = remember { SnackbarHostState() }

    val bundledIds = remember { BundledThemes.all.map { it.id }.toSet() }

    val activeContext = remember(state.settings.contextConfig) {
        if (!state.settings.contextConfig.enabled) null
        else state.settings.contextConfig.activeContext(LocalTime.now().hour)
    }
    val contextApps = remember(activeContext, state.settings.contextConfig, state.appsByKey, state.sortedApps) {
        if (activeContext == null) emptyList()
        else {
            val chosenKeys = state.settings.contextConfig.appsByContext[activeContext.name].orEmpty()
            if (chosenKeys.isNotEmpty()) chosenKeys.mapNotNull { state.appsByKey[it] }
            else emptyList()
        }
    }

    // Home button fix: close drawer, galleries, creator, settings, and dialogs whenever Home is pressed
    LaunchedEffect(state.homeResetSignal) {
        if (state.homeResetSignal > 0) {
            overlay = OverlayScreen.NONE
            selectedAppForMenu = null
            selectedFolder = null
            selectedWidgetForMenu = null
            widgetPickerTarget = null
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is LauncherEvent.Toast -> snackbarHostState.showSnackbar(event.message)
                is LauncherEvent.ShareThemeFile,
                is LauncherEvent.ShareBackupFile,
                is LauncherEvent.DeleteAppWidgetId,
                -> Unit // Handled by MainActivity
            }
        }
    }

    BackHandler(enabled = overlay != OverlayScreen.NONE || widgetPickerTarget != null || selectedFolder != null) {
        when {
            selectedFolder != null -> selectedFolder = null
            widgetPickerTarget != null -> widgetPickerTarget = null
            overlay == OverlayScreen.THEME_CREATOR -> overlay = OverlayScreen.THEMES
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
                activeContextLabel = activeContext,
                contextApps = contextApps,
                gestures = state.settings.gestures,
                showCroissantRover = state.settings.croissantRoverLiveBgEnabled,
                isScreenActive = isScreenActive && overlay == OverlayScreen.NONE,
                clockConfig = state.settings.clockConfig,
                sortMode = state.settings.sortMode,
                widgetViewFactory = widgetViewFactory,
                onAppClick = { viewModel.launchApp(it) },
                onAppLongClick = { selectedAppForMenu = it },
                onWebSearch = onWebSearch,
                onFolderClick = { selectedFolder = it },
                onEmptyCellLongClick = { page, row, col ->
                    widgetPickerTarget = Triple(page, row, col)
                },
                onDoubleTapEmptySpace = onDoubleTapLock,
                onSwipeDownNotifications = onSwipeDownNotifications,
                onWidgetManageClick = { selectedWidgetForMenu = it },
                onOpenDrawer = { overlay = OverlayScreen.DRAWER },
                onSortAndCompact = { viewModel.sortAndCompact() },
                onChangeSortMode = { mode -> viewModel.updateSettings(state.settings.copy(sortMode = mode)) },
                onOpenThemes = { overlay = OverlayScreen.THEMES },
                onOpenSettings = { overlay = OverlayScreen.SETTINGS },
                onRequestDefaultLauncher = onRequestDefaultLauncher,
                onDismissDefaultBanner = { viewModel.dismissDefaultBanner() },
                leftPanelConfig = state.settings.leftPanelConfig,
                onOpenLeftPanelApp = {
                    val pkg = state.settings.leftPanelConfig.appPackageName
                    val target = state.installedApps.firstOrNull { it.packageName == pkg }
                    if (target != null) {
                        viewModel.launchApp(target)
                    } else {
                        overlay = OverlayScreen.SETTINGS
                    }
                },
                hasCalendarPermission = state.hasCalendarPermission,
                todayEvents = state.todayEvents,
                batteryStorage = state.batteryStorage,
                recentlyInstalledApps = state.recentlyInstalledApps,
                localNoteText = state.settings.localNoteText,
                onRequestCalendarPermission = {
                    calendarPermissionLauncher.launch(android.Manifest.permission.READ_CALENDAR)
                },
                onRefreshLocalPanel = { viewModel.refreshLocalPanel() },
                onOpenQuickToggle = { toggleId ->
                    when (toggleId) {
                        "shade" -> onSwipeDownNotifications()
                        "lock" -> onDoubleTapLock()
                        "wifi" -> runCatching {
                            context.startActivity(
                                android.content.Intent(android.provider.Settings.ACTION_WIFI_SETTINGS)
                                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                            )
                        }
                        "bluetooth" -> runCatching {
                            context.startActivity(
                                android.content.Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)
                                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                            )
                        }
                        "display" -> runCatching {
                            context.startActivity(
                                android.content.Intent(android.provider.Settings.ACTION_DISPLAY_SETTINGS)
                                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                            )
                        }
                        "sound" -> runCatching {
                            context.startActivity(
                                android.content.Intent(android.provider.Settings.ACTION_SOUND_SETTINGS)
                                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                            )
                        }
                    }
                },
                onLocalNoteChange = { viewModel.updateLocalNote(it) },
                onAutoFolder = { viewModel.autoFolderByCategory() },
                showSystemColorsHint = state.showSystemColorsHint,
                onOpenWallpaperAndStyle = {
                    com.tidyhome.launcher.ui.components.openWallpaperAndStyleSettings(context)
                },
                onDismissSystemColorsHint = { viewModel.dismissSystemColorsHint() },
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
                    sortLabel = state.settings.sortMode.displayLabel,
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
                    onSelectBundledWallpaper = { viewModel.offerBundledWallpaper(it) },
                    onCreateThemeClick = { overlay = OverlayScreen.THEME_CREATOR },
                    onApplyTheme = { viewModel.applyTheme(it) },
                    onExportTheme = { viewModel.exportTheme(it) },
                    onImportThemeClick = onImportThemeClick,
                    onDeleteCustomTheme = { viewModel.deleteCustomTheme(it) },
                    onDismiss = { overlay = OverlayScreen.NONE },
                )
            }

            AnimatedVisibility(
                visible = overlay == OverlayScreen.THEME_CREATOR,
                enter = fadeIn() + slideInVertically { it / 6 },
                exit = fadeOut() + slideOutVertically { it / 6 },
            ) {
                ThemeCreatorScreen(
                    baseTheme = state.activeTheme,
                    sampleApps = state.sortedApps,
                    onSaveTheme = { viewModel.saveCustomTheme(it) },
                    onExportTheme = { viewModel.exportTheme(it) },
                    onDismiss = { overlay = OverlayScreen.THEMES },
                )
            }

            state.pendingWallpaperOffer?.let { offeredWallpaper ->
                WallpaperOfferDialog(
                    theme = state.activeTheme,
                    wallpaper = offeredWallpaper,
                    isThemeApplyFlow = state.isThemeApplyOffer,
                    onAccept = {
                        viewModel.acceptWallpaperOffer(applyHome = true, applyLock = false)
                        if (state.isThemeApplyOffer) overlay = OverlayScreen.NONE
                    },
                    onAcceptLockOnly = {
                        viewModel.acceptWallpaperOffer(applyHome = false, applyLock = true)
                        if (state.isThemeApplyOffer) overlay = OverlayScreen.NONE
                    },
                    onAcceptBoth = {
                        viewModel.acceptWallpaperOffer(applyHome = true, applyLock = true)
                        if (state.isThemeApplyOffer) overlay = OverlayScreen.NONE
                    },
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
                    folderCount = state.layout.folders.size,
                    canUndoAutoFolder = state.canUndoAutoFolder,
                    widgetCount = state.layout.widgets.size,
                    appCount = state.installedApps.size,
                    pageCount = state.layout.totalPages,
                    gapCount = state.gapCount,
                    onRequestDefaultLauncher = onRequestDefaultLauncher,
                    onRequestUsageAccess = onRequestUsageAccess,
                    onRequestAccessibilitySettings = onRequestAccessibilitySettings,
                    onUpdateSettings = { viewModel.updateSettings(it) },
                    onSortAndCompact = { viewModel.sortAndCompact() },
                    onAutoFolder = { viewModel.autoFolderByCategory() },
                    onUndoAutoFolder = { viewModel.undoAutoFolder() },
                    onSetContextOverride = { viewModel.setContextOverride(it) },
                    onExportBackup = { viewModel.exportFullBackup() },
                    onImportBackup = onImportBackupClick,
                    onOpenWidgetPicker = { widgetPickerTarget = Triple(0, 0, 0) },
                    onAddLeftPanelWidget = {},
                    installedApps = state.sortedApps,
                    installedIconPacks = state.installedIconPacks,
                    customIconCount = state.customIconCount,
                    onImportZipIconPack = {
                        zipIconPackPicker.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream"))
                    },
                    onApplyIconPack = { pkg, label -> viewModel.applyInstalledIconPack(pkg, label) },
                    onResetAllCustomIcons = { viewModel.resetAllCustomIcons() },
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

            // Open Folder Dialog
            selectedFolder?.let { folder ->
                val liveFolder = state.layout.folders.firstOrNull { it.id == folder.id }
                if (liveFolder == null) {
                    selectedFolder = null
                } else {
                    val memberApps = liveFolder.memberComponentKeys.mapNotNull { state.appsByKey[it] }
                    val others = state.layout.folders.filterNot { it.id == liveFolder.id }
                    FolderDialog(
                        folder = liveFolder,
                        memberApps = memberApps,
                        otherFolders = others,
                        theme = state.activeTheme,
                        onLaunchApp = { viewModel.launchApp(it) },
                        onRemoveApp = { viewModel.removeAppFromFolder(liveFolder.id, it.componentKey) },
                        onRenameFolder = { viewModel.renameFolder(liveFolder.id, it) },
                        onMergeInto = { targetId -> viewModel.mergeFolders(liveFolder.id, targetId) },
                        onSplitFolder = { viewModel.splitFolder(liveFolder.id) },
                        onDismiss = { selectedFolder = null },
                    )
                }
            }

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
                                    pendingIconTargetApp = app
                                    singleIconPicker.launch(arrayOf("image/png", "image/webp", "image/jpeg", "image/gif", "image/bmp", "image/*"))
                                    selectedAppForMenu = null
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Change icon (PNG / WebP / JPG / GIF)")
                            }
                            if (viewModel.hasCustomIcon(app.componentKey)) {
                                TextButton(
                                    onClick = {
                                        viewModel.resetCustomIcon(app)
                                        selectedAppForMenu = null
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text("Reset custom icon")
                                }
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
