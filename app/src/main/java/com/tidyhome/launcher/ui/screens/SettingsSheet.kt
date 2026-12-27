package com.tidyhome.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tidyhome.launcher.domain.GridDimensions
import com.tidyhome.launcher.model.LauncherSettings
import com.tidyhome.launcher.model.LauncherTheme
import com.tidyhome.launcher.ui.theme.toComposeColor
import com.tidyhome.launcher.ui.theme.toComposeFontFamily
import com.tidyhome.launcher.ui.theme.toComposeShape

@Composable
fun SettingsSheet(
    theme: LauncherTheme,
    settings: LauncherSettings,
    grid: GridDimensions,
    isDefaultLauncher: Boolean,
    hasUsageAccess: Boolean,
    pinnedCount: Int,
    folderCount: Int = 0,
    canUndoAutoFolder: Boolean = false,
    widgetCount: Int,
    appCount: Int,
    pageCount: Int,
    gapCount: Int,
    onRequestDefaultLauncher: () -> Unit,
    onRequestUsageAccess: () -> Unit,
    onRequestAccessibilitySettings: () -> Unit = {},
    onUpdateSettings: (LauncherSettings) -> Unit,
    onSortAndCompact: () -> Unit,
    onAutoFolder: () -> Unit = {},
    onUndoAutoFolder: () -> Unit = {},
    onSetContextOverride: (com.tidyhome.launcher.model.DayContext?) -> Unit = {},
    onExportBackup: () -> Unit = {},
    onImportBackup: () -> Unit = {},
    onOpenWidgetPicker: () -> Unit,
    onAddLeftPanelWidget: () -> Unit = {},
    installedApps: List<com.tidyhome.launcher.model.AppInfo> = emptyList(),
    installedIconPacks: List<com.tidyhome.launcher.data.InstalledIconPack> = emptyList(),
    customIconCount: Int = 0,
    onImportZipIconPack: () -> Unit = {},
    onApplyIconPack: (String, String) -> Unit = { _, _ -> },
    onResetAllCustomIcons: () -> Unit = {},
    onOpenThemes: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = theme.colors.backgroundHex.toComposeColor()
    val surface = theme.colors.surfaceHex.toComposeColor()
    val onBg = theme.colors.onBackgroundHex.toComposeColor()
    val muted = theme.colors.onSurfaceMutedHex.toComposeColor()
    val primary = theme.colors.primaryHex.toComposeColor()
    val fontFamily = theme.typography.fontFamily.toComposeFontFamily()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bg),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Settings",
                    color = onBg,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(surface)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close settings",
                        tint = onBg,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            // Default Launcher Role card
            SectionCard(surface = surface, border = onBg.copy(alpha = 0.1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (isDefaultLauncher) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesomeMosaic,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isDefaultLauncher) "Default Home Launcher" else "Not Default Launcher",
                            color = onBg,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = if (isDefaultLauncher) "TidyHome is active as your home screen."
                            else "Set TidyHome as your default home app.",
                            color = muted,
                            fontSize = 12.sp,
                        )
                    }
                    if (!isDefaultLauncher) {
                        Button(
                            onClick = onRequestDefaultLauncher,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primary,
                                contentColor = if (theme.isDark) Color(0xFF0A0F1D) else Color.White,
                            ),
                        ) {
                            Text("Set", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Layout summary + Sort & Compact + Auto-Folders + Add Widget
            SectionCard(surface = surface, border = onBg.copy(alpha = 0.1f)) {
                Text(
                    text = "Home Screen Organizer",
                    color = onBg,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$appCount apps · $pinnedCount pinned · $folderCount folder(s) · $widgetCount widget(s) · $pageCount page(s) · $gapCount gap(s)",
                    color = muted,
                    fontSize = 12.sp,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onSortAndCompact,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primary,
                            contentColor = if (theme.isDark) Color(0xFF0A0F1D) else Color.White,
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SortByAlpha,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sort & Compact", fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenWidgetPicker()
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Widgets,
                            contentDescription = null,
                            tint = onBg,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Widget", color = onBg, fontSize = 12.5.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onAutoFolder,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Auto-folder by category", color = primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (canUndoAutoFolder || folderCount > 0) {
                        OutlinedButton(onClick = onUndoAutoFolder) {
                            Text("Undo", color = onBg, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Sort order", color = onBg, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    com.tidyhome.launcher.model.SortMode.entries.forEach { mode ->
                        val selected = settings.sortMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) primary.copy(alpha = 0.22f) else onBg.copy(alpha = 0.06f))
                                .border(1.dp, if (selected) primary else muted.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
                                .clickable { onUpdateSettings(settings.copy(sortMode = mode)) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = mode.shortLabel,
                                color = if (selected) primary else onBg,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                ToggleRow(
                    title = "Auto-compact on install / uninstall",
                    subtitle = "Keeps pinned favorites, folders & widgets intact while sorting apps",
                    checked = settings.autoCompactOnPackageChange,
                    onBg = onBg,
                    muted = muted,
                    onCheckedChange = { onUpdateSettings(settings.copy(autoCompactOnPackageChange = it)) },
                )
                Spacer(modifier = Modifier.height(8.dp))
                ToggleRow(
                    title = "Keep dock apps separate from home",
                    subtitle = "Pinned dock icons won't repeat on home pages",
                    checked = settings.keepDockSeparateFromHome,
                    onBg = onBg,
                    muted = muted,
                    onCheckedChange = { onUpdateSettings(settings.copy(keepDockSeparateFromHome = it)) },
                )
                Spacer(modifier = Modifier.height(8.dp))
                ToggleRow(
                    title = "Show quick action bar on home",
                    subtitle = "Displays Sort/Compact, Themes, and Settings pills in the header",
                    checked = settings.showHomeActionBar,
                    onBg = onBg,
                    muted = muted,
                    onCheckedChange = { onUpdateSettings(settings.copy(showHomeActionBar = it)) },
                )
            }

            // Customizable Clock & Date card
            SectionCard(surface = surface, border = onBg.copy(alpha = 0.1f)) {
                val cc = settings.clockConfig
                Text("Clock & Date", color = onBg, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                ToggleRow(
                    title = "Show clock",
                    subtitle = "Display time on the main home page",
                    checked = cc.showClock,
                    onBg = onBg,
                    muted = muted,
                    onCheckedChange = { onUpdateSettings(settings.copy(clockConfig = cc.copy(showClock = it))) },
                )
                Spacer(modifier = Modifier.height(6.dp))
                ToggleRow(
                    title = "Show date",
                    subtitle = "Display date underneath the clock",
                    checked = cc.showDate,
                    onBg = onBg,
                    muted = muted,
                    onCheckedChange = { onUpdateSettings(settings.copy(clockConfig = cc.copy(showDate = it))) },
                )
                Spacer(modifier = Modifier.height(6.dp))
                ToggleRow(
                    title = "24-hour format",
                    subtitle = "Use 14:30 instead of 2:30",
                    checked = cc.use24Hour,
                    onBg = onBg,
                    muted = muted,
                    onCheckedChange = { onUpdateSettings(settings.copy(clockConfig = cc.copy(use24Hour = it))) },
                )
                Spacer(modifier = Modifier.height(6.dp))
                ToggleRow(
                    title = "Show seconds",
                    subtitle = "Updates every second while home screen is visible",
                    checked = cc.showSeconds,
                    onBg = onBg,
                    muted = muted,
                    onCheckedChange = { onUpdateSettings(settings.copy(clockConfig = cc.copy(showSeconds = it))) },
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text("Date format", color = onBg, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    com.tidyhome.launcher.model.DateFormatStyle.entries.forEach { style ->
                        val selected = cc.dateFormat == style
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) primary.copy(alpha = 0.22f) else onBg.copy(alpha = 0.06f))
                                .border(1.dp, if (selected) primary else muted.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
                                .clickable { onUpdateSettings(settings.copy(clockConfig = cc.copy(dateFormat = style))) }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(style.label, color = if (selected) primary else onBg, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Clock size", color = onBg, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    com.tidyhome.launcher.model.ClockSize.entries.forEach { sz ->
                        val selected = cc.size == sz
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) primary.copy(alpha = 0.22f) else onBg.copy(alpha = 0.06f))
                                .border(1.dp, if (selected) primary else muted.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
                                .clickable { onUpdateSettings(settings.copy(clockConfig = cc.copy(size = sz))) }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(sz.label, color = if (selected) primary else onBg, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Alignment", color = onBg, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    com.tidyhome.launcher.model.ClockAlignment.entries.forEach { align ->
                        val selected = cc.alignment == align
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) primary.copy(alpha = 0.22f) else onBg.copy(alpha = 0.06f))
                                .border(1.dp, if (selected) primary else muted.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
                                .clickable { onUpdateSettings(settings.copy(clockConfig = cc.copy(alignment = align))) }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(align.label, color = if (selected) primary else onBg, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                        }
                    }
                }
            }

            // Phase 2: Context Row (clock-only, off by default)
            SectionCard(surface = surface, border = onBg.copy(alpha = 0.1f)) {
                ToggleRow(
                    title = "Context row (time of day)",
                    subtitle = "Clock-only: Morning, Workday, Evening, Night. No location or tracking.",
                    checked = settings.contextConfig.enabled,
                    onBg = onBg,
                    muted = muted,
                    onCheckedChange = {
                        onUpdateSettings(settings.copy(contextConfig = settings.contextConfig.copy(enabled = it)))
                    },
                )
                if (settings.contextConfig.enabled) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Manual override (or follow clock)", color = muted, fontSize = 11.5.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val opts: List<Pair<com.tidyhome.launcher.model.DayContext?, String>> = listOf(
                            null to "Auto",
                            com.tidyhome.launcher.model.DayContext.MORNING to "AM",
                            com.tidyhome.launcher.model.DayContext.WORKDAY to "Work",
                            com.tidyhome.launcher.model.DayContext.EVENING to "Eve",
                            com.tidyhome.launcher.model.DayContext.NIGHT to "Night",
                        )
                        opts.forEach { (ctx, label) ->
                            val selected = settings.contextConfig.manualOverride == ctx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) primary.copy(alpha = 0.22f) else onBg.copy(alpha = 0.06f))
                                    .border(1.dp, if (selected) primary else muted.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
                                    .clickable { onSetContextOverride(ctx) }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) primary else onBg,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }

            // Phase 2: Gestures (each individually toggleable)
            SectionCard(surface = surface, border = onBg.copy(alpha = 0.1f)) {
                Text("Gestures", color = onBg, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                ToggleRow(
                    title = "Double-tap empty space to lock",
                    subtitle = "Uses optional lock-only Accessibility Service (reads zero content)",
                    checked = settings.gestures.doubleTapToLock,
                    onBg = onBg,
                    muted = muted,
                    onCheckedChange = {
                        onUpdateSettings(settings.copy(gestures = settings.gestures.copy(doubleTapToLock = it)))
                    },
                )
                if (settings.gestures.doubleTapToLock) {
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(onClick = onRequestAccessibilitySettings, modifier = Modifier.fillMaxWidth()) {
                        Text("Open Accessibility Settings", color = primary, fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                ToggleRow(
                    title = "Swipe down to expand notifications",
                    subtitle = "Does not interfere with swipe-up app drawer or page swipes",
                    checked = settings.gestures.swipeDownNotifications,
                    onBg = onBg,
                    muted = muted,
                    onCheckedChange = {
                        onUpdateSettings(settings.copy(gestures = settings.gestures.copy(swipeDownNotifications = it)))
                    },
                )
                Spacer(modifier = Modifier.height(8.dp))
                ToggleRow(
                    title = "Croissant Rover live patrol (signature)",
                    subtitle = "Optional amber-eyed rover patrolling above dock · pauses in background",
                    checked = settings.croissantRoverLiveBgEnabled,
                    onBg = onBg,
                    muted = muted,
                    onCheckedChange = { onUpdateSettings(settings.copy(croissantRoverLiveBgEnabled = it)) },
                )
            }

            // Left of Home (Discover-style panel)
            var showLeftPanelAppPicker by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
            val lp = settings.leftPanelConfig
            SectionCard(surface = surface, border = onBg.copy(alpha = 0.1f)) {
                Text("Left of Home (Local Hub)", color = onBg, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Swipe right from page 1 for a 100% on-device hub (agenda, quick toggles, battery/storage, context & recent apps, scratchpad, folders) or to launch an app.",
                    color = muted,
                    fontSize = 11.5.sp,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    com.tidyhome.launcher.model.LeftPanelMode.entries.forEach { mode ->
                        val selected = lp.mode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) primary.copy(alpha = 0.22f) else onBg.copy(alpha = 0.06f))
                                .border(1.dp, if (selected) primary else muted.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
                                .clickable { onUpdateSettings(settings.copy(leftPanelConfig = lp.copy(mode = mode))) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = mode.label,
                                color = if (selected) primary else onBg,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
                if (lp.mode == com.tidyhome.launcher.model.LeftPanelMode.LOCAL_PANEL) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Strictly offline — no INTERNET permission, no ads, no tracking. Calendar agenda is optional.",
                        color = muted,
                        fontSize = 11.sp,
                    )
                } else if (lp.mode == com.tidyhome.launcher.model.LeftPanelMode.OPEN_APP) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showLeftPanelAppPicker = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        val chosen = lp.appLabel ?: "Choose app to launch"
                        Text("App: $chosen", color = primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            if (showLeftPanelAppPicker) {
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { showLeftPanelAppPicker = false },
                    containerColor = surface,
                    title = { Text("Swipe left to open…", color = onBg, fontWeight = FontWeight.SemiBold) },
                    text = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(320.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            installedApps.forEach { app ->
                                val isCurrent = app.packageName == lp.appPackageName
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isCurrent) primary.copy(alpha = 0.16f) else Color.Transparent)
                                        .clickable {
                                            onUpdateSettings(
                                                settings.copy(
                                                    leftPanelConfig = lp.copy(
                                                        mode = com.tidyhome.launcher.model.LeftPanelMode.OPEN_APP,
                                                        appPackageName = app.packageName,
                                                        appLabel = app.label,
                                                    ),
                                                ),
                                            )
                                            showLeftPanelAppPicker = false
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = app.label,
                                        color = if (isCurrent) primary else onBg,
                                        fontSize = 14.sp,
                                        fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        androidx.compose.material3.TextButton(onClick = { showLeftPanelAppPicker = false }) {
                            Text("Close", color = onBg)
                        }
                    },
                )
            }

            // Icon Shape Override (5 built-in + 20 custom vector masks)
            SectionCard(surface = surface, border = onBg.copy(alpha = 0.1f)) {
                Text("Icon Shape", color = onBg, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                val activeLabel = settings.iconShapeOverride?.displayLabel ?: "Theme default"
                Text(
                    "Current: $activeLabel · applies cleanly to home, dock & folders",
                    color = muted,
                    fontSize = 11.5.sp,
                )
                Spacer(modifier = Modifier.height(10.dp))
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        val isSelected = settings.iconShapeOverride == null
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(66.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) primary.copy(alpha = 0.18f) else onBg.copy(alpha = 0.05f))
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) primary else muted.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable { onUpdateSettings(settings.copy(iconShapeOverride = null)) }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(theme.icons.shape.toComposeShape())
                                    .background(primary.copy(alpha = 0.72f)),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Default",
                                color = if (isSelected) primary else onBg,
                                fontSize = 9.5.sp,
                                maxLines = 1,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                    items(com.tidyhome.launcher.model.IconShapeStyle.entries.size) { index ->
                        val style = com.tidyhome.launcher.model.IconShapeStyle.entries[index]
                        val isSelected = settings.iconShapeOverride == style
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(66.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) primary.copy(alpha = 0.18f) else onBg.copy(alpha = 0.05f))
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) primary else muted.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable { onUpdateSettings(settings.copy(iconShapeOverride = style)) }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(style.toComposeShape())
                                    .background(primary.copy(alpha = 0.85f)),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = style.displayLabel.substringBefore(" "),
                                color = if (isSelected) primary else onBg,
                                fontSize = 9.5.sp,
                                maxLines = 1,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("Themed Icons (Monochrome)", color = onBg, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Pixel-style monochrome tint from the active theme. Falls back gracefully for apps without a monochrome icon layer.",
                    color = muted,
                    fontSize = 10.5.sp,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val options = listOf(null to "Default", true to "On", false to "Off")
                    options.forEach { (value, label) ->
                        val selected = settings.themedIconsOverride == value
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) primary.copy(alpha = 0.22f) else onBg.copy(alpha = 0.06f))
                                .border(1.dp, if (selected) primary else muted.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
                                .clickable { onUpdateSettings(settings.copy(themedIconsOverride = value)) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                color = if (selected) primary else onBg,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            // Custom Icons & Icon Packs (PNG, WebP, JPEG, GIF, BMP, .zip, Android APK packs)
            SectionCard(surface = surface, border = onBg.copy(alpha = 0.1f)) {
                Text("Custom Icons & Icon Packs", color = onBg, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Formats: PNG, WebP, JPEG, GIF, BMP, .zip packs (matched by app name), and installed Android icon packs (Nova / ADW / Go). Long-press any app to change its individual icon.",
                    color = muted,
                    fontSize = 11.5.sp,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onImportZipIconPack,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Import .zip pack", color = primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (customIconCount > 0) {
                        OutlinedButton(onClick = onResetAllCustomIcons) {
                            Text("Reset ($customIconCount)", color = onBg, fontSize = 12.sp)
                        }
                    }
                }
                if (installedIconPacks.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Installed icon packs", color = muted, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    installedIconPacks.forEach { pack ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(onBg.copy(alpha = 0.05f))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pack.label, color = onBg, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text(pack.packageName, color = muted, fontSize = 10.sp, maxLines = 1)
                            }
                            OutlinedButton(onClick = { onApplyIconPack(pack.packageName, pack.label) }) {
                                Text("Apply", color = primary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Phase 2: Local Backup / Restore (SAF only, no cloud/account)
            SectionCard(surface = surface, border = onBg.copy(alpha = 0.1f)) {
                Text("Backup & Restore (Local Only)", color = onBg, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text("One .tidybackup.json file: pages, dock, pins, folders, theme & settings.", color = muted, fontSize = 11.5.sp)
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onExportBackup, modifier = Modifier.weight(1f)) {
                        Text("Export backup", color = onBg, fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = onImportBackup, modifier = Modifier.weight(1f)) {
                        Text("Restore file", color = primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Optional Most-Used row (Usage Access)
            SectionCard(surface = surface, border = onBg.copy(alpha = 0.1f)) {
                ToggleRow(
                    title = "Show Most-Used row (optional)",
                    subtitle = if (hasUsageAccess) {
                        "Usage Access granted · computed strictly on-device"
                    } else {
                        "Optional: grant Usage Access to show a compact row of frequent apps above the dock"
                    },
                    checked = settings.showMostUsedRow,
                    onBg = onBg,
                    muted = muted,
                    onCheckedChange = { onUpdateSettings(settings.copy(showMostUsedRow = it)) },
                )
                if (settings.showMostUsedRow && !hasUsageAccess) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onRequestUsageAccess,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Grant Usage Access in Settings", color = primary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Grid Overrides
            SectionCard(surface = surface, border = onBg.copy(alpha = 0.1f)) {
                Text(
                    text = "Grid & Dock Overrides",
                    color = onBg,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Leave on Theme to let each theme set its own spacing.",
                    color = muted,
                    fontSize = 11.5.sp,
                )
                Spacer(modifier = Modifier.height(12.dp))

                ChoiceChipRow(
                    label = "Columns",
                    options = listOf(null to "Theme", 3 to "3", 4 to "4", 5 to "5", 6 to "6"),
                    selected = settings.gridColumnsOverride,
                    primary = primary,
                    onBg = onBg,
                    muted = muted,
                    onSelect = { onUpdateSettings(settings.copy(gridColumnsOverride = it)) },
                )
                Spacer(modifier = Modifier.height(10.dp))
                ChoiceChipRow(
                    label = "Rows",
                    options = listOf(null to "Theme", 4 to "4", 5 to "5", 6 to "6", 7 to "7"),
                    selected = settings.gridRowsOverride,
                    primary = primary,
                    onBg = onBg,
                    muted = muted,
                    onSelect = { onUpdateSettings(settings.copy(gridRowsOverride = it)) },
                )
                Spacer(modifier = Modifier.height(10.dp))
                ChoiceChipRow(
                    label = "Dock icons",
                    options = listOf(null to "Theme", 3 to "3", 4 to "4", 5 to "5"),
                    selected = settings.dockIconCountOverride,
                    primary = primary,
                    onBg = onBg,
                    muted = muted,
                    onSelect = { onUpdateSettings(settings.copy(dockIconCountOverride = it)) },
                )
            }

            // Quick jump to Theme Library
            SectionCard(surface = surface, border = onBg.copy(alpha = 0.1f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenThemes() },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Active theme: ${theme.name}",
                            color = onBg,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "${com.tidyhome.launcher.data.BundledThemes.all.size} bundled themes · preview, apply, import, or share",
                            color = muted,
                            fontSize = 12.sp,
                        )
                    }
                }
            }

            // Privacy statement
            SectionCard(surface = surface, border = onBg.copy(alpha = 0.08f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = Color(0xFF34D399),
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "100% On-Device & Private",
                            color = onBg,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "TidyHome requests no INTERNET permission, collects no analytics, and shows no ads.",
                            color = muted,
                            fontSize = 11.5.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    surface: Color,
    border: Color,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(surface)
            .border(1.dp, border, RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) {
        content()
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onBg: Color,
    muted: Color,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = onBg, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = muted, fontSize = 11.5.sp)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ChoiceChipRow(
    label: String,
    options: List<Pair<Int?, String>>,
    selected: Int?,
    primary: Color,
    onBg: Color,
    muted: Color,
    onSelect: (Int?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = label, color = onBg, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            options.forEach { (value, text) ->
                val isSelected = value == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) primary.copy(alpha = 0.22f) else onBg.copy(alpha = 0.06f))
                        .border(
                            width = 1.dp,
                            color = if (isSelected) primary else muted.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(10.dp),
                        )
                        .clickable { onSelect(value) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = text,
                        color = if (isSelected) primary else onBg,
                        fontSize = 11.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}
