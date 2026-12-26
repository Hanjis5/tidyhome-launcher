package com.tidyhome.launcher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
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
    onRequestDefaultLauncher: () -> Unit,
    onImportThemeClick: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var overlay by remember { mutableStateOf(OverlayScreen.NONE) }
    var selectedAppForMenu by remember { mutableStateOf<AppInfo?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    val bundledIds = remember { BundledThemes.all.map { it.id }.toSet() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is LauncherEvent.Toast -> snackbarHostState.showSnackbar(event.message)
                is LauncherEvent.ShareThemeFile -> Unit // Handled by Activity
            }
        }
    }

    // Back gesture returns from Drawer/Themes/Settings to Home (and swallows back on Home)
    BackHandler(enabled = overlay != OverlayScreen.NONE) {
        overlay = OverlayScreen.NONE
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
                onAppClick = { viewModel.launchApp(it) },
                onAppLongClick = { selectedAppForMenu = it },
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
                    onApplyTheme = { viewModel.applyTheme(it) },
                    onExportTheme = { viewModel.exportTheme(it) },
                    onImportThemeClick = onImportThemeClick,
                    onDeleteCustomTheme = { viewModel.deleteCustomTheme(it) },
                    onDismiss = { overlay = OverlayScreen.NONE },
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
                    appCount = state.installedApps.size,
                    pageCount = state.layout.totalPages,
                    gapCount = state.gapCount,
                    onRequestDefaultLauncher = onRequestDefaultLauncher,
                    onUpdateSettings = { viewModel.updateSettings(it) },
                    onSortAndCompact = { viewModel.sortAndCompact() },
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

            // Long-press app action dialog
            selectedAppForMenu?.let { app ->
                val pinned = viewModel.isPinnedToDock(app)
                AlertDialog(
                    onDismissRequest = { selectedAppForMenu = null },
                    title = { Text(app.label) },
                    text = {
                        Column {
                            Text(app.packageName)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(if (pinned) "Currently pinned to dock." else "Tap an action below.")
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                viewModel.toggleDockPin(app)
                                selectedAppForMenu = null
                            },
                        ) {
                            Text(if (pinned) "Unpin from Dock" else "Pin to Dock")
                        }
                    },
                    dismissButton = {
                        Box {
                            Column(horizontalAlignment = Alignment.End) {
                                TextButton(
                                    onClick = {
                                        viewModel.openAppInfo(app)
                                        selectedAppForMenu = null
                                    },
                                ) {
                                    Text("App Info")
                                }
                                TextButton(
                                    onClick = {
                                        viewModel.requestUninstall(app)
                                        selectedAppForMenu = null
                                    },
                                ) {
                                    Text("Uninstall")
                                }
                            }
                        }
                    },
                )
            }
        }
    }
}
