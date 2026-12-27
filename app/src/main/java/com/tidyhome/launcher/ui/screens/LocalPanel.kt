package com.tidyhome.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tidyhome.launcher.data.AgendaEvent
import com.tidyhome.launcher.data.BatteryStorageStatus
import com.tidyhome.launcher.data.LocalPanelHelper
import com.tidyhome.launcher.model.AppInfo
import com.tidyhome.launcher.model.DayContext
import com.tidyhome.launcher.model.HomeFolder
import com.tidyhome.launcher.model.LauncherTheme
import com.tidyhome.launcher.ui.components.AppIconTile
import com.tidyhome.launcher.ui.theme.toComposeColor
import com.tidyhome.launcher.ui.theme.toComposeFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LocalDashboardPanel(
    theme: LauncherTheme,
    hasCalendarPermission: Boolean,
    todayEvents: List<AgendaEvent>,
    use24Hour: Boolean,
    batteryStorage: BatteryStorageStatus,
    activeContext: DayContext?,
    contextApps: List<AppInfo>,
    mostUsedApps: List<AppInfo>,
    recentlyInstalledApps: List<AppInfo>,
    localNoteText: String,
    folders: List<HomeFolder>,
    onRequestCalendarPermission: () -> Unit,
    onRefreshPanel: () -> Unit,
    onOpenQuickToggle: (String) -> Unit,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    onNoteChange: (String) -> Unit,
    onFolderClick: (HomeFolder) -> Unit,
    onAutoFolder: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val surface = theme.colors.surfaceHex.toComposeColor()
    val onBg = theme.colors.onBackgroundHex.toComposeColor()
    val muted = theme.colors.onSurfaceMutedHex.toComposeColor()
    val primary = theme.colors.primaryHex.toComposeColor()
    val fontFamily = theme.typography.fontFamily.toComposeFontFamily()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(surface.copy(alpha = 0.88f))
            .border(1.dp, onBg.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
            .padding(14.dp),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Local Hub",
                    color = onBg,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                )
                Text(
                    text = "100% on-device · zero network · no tracking",
                    color = muted,
                    fontSize = 10.5.sp,
                    fontFamily = fontFamily,
                )
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(onBg.copy(alpha = 0.08f))
                    .clickable { onRefreshPanel() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Refresh local hub",
                    tint = onBg,
                    modifier = Modifier.size(17.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // 1. Today's Agenda (optional READ_CALENDAR)
            LocalCard(onBg = onBg) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    CardHeader(icon = Icons.Rounded.CalendarToday, title = "Today's Agenda", primary = primary, onBg = onBg, fontFamily = fontFamily)
                    if (!hasCalendarPermission) {
                        Text(
                            text = "Optional",
                            color = muted,
                            fontSize = 10.sp,
                            fontFamily = fontFamily,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                when {
                    !hasCalendarPermission -> {
                        Text(
                            text = "Grant calendar access to see today's events locally. Nothing ever leaves your phone.",
                            color = muted,
                            fontSize = 11.5.sp,
                            fontFamily = fontFamily,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(onClick = onRequestCalendarPermission) {
                            Text("Enable calendar agenda", color = primary, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    todayEvents.isEmpty() -> {
                        Text(
                            text = "No events scheduled for today.",
                            color = muted,
                            fontSize = 12.sp,
                            fontFamily = fontFamily,
                        )
                    }
                    else -> {
                        todayEvents.forEach { ev ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(primary),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ev.title,
                                        color = onBg,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontFamily = fontFamily,
                                    )
                                    Text(
                                        text = LocalPanelHelper.formatEventTime(ev, use24Hour),
                                        color = muted,
                                        fontSize = 10.5.sp,
                                        fontFamily = fontFamily,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Quick Toggles
            LocalCard(onBg = onBg) {
                CardHeader(icon = Icons.Rounded.Brightness6, title = "Quick Toggles", primary = primary, onBg = onBg, fontFamily = fontFamily)
                Spacer(modifier = Modifier.height(8.dp))
                val toggles = listOf(
                    Triple("wifi", "Wi-Fi", Icons.Rounded.Wifi),
                    Triple("bluetooth", "Bluetooth", Icons.Rounded.Bluetooth),
                    Triple("display", "Display", Icons.Rounded.Brightness6),
                    Triple("sound", "Sound", Icons.Rounded.VolumeUp),
                    Triple("shade", "Shade", Icons.Rounded.Notifications),
                    Triple("lock", "Lock", Icons.Rounded.Lock),
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    maxItemsInEachRow = 3,
                ) {
                    toggles.forEach { (id, label, icon) ->
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(onBg.copy(alpha = 0.06f))
                                .border(1.dp, onBg.copy(alpha = 0.10f), RoundedCornerShape(12.dp))
                                .clickable { onOpenQuickToggle(id) }
                                .padding(horizontal = 8.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = primary,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = label,
                                color = onBg,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                fontFamily = fontFamily,
                            )
                        }
                    }
                }
            }

            // 3. Battery & Storage
            LocalCard(onBg = onBg) {
                val batteryIcon = if (batteryStorage.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd
                CardHeader(icon = batteryIcon, title = "Battery & Storage", primary = primary, onBg = onBg, fontFamily = fontFamily)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (batteryStorage.isCharging) "Battery · ${batteryStorage.batteryPercent}% (Charging)" else "Battery · ${batteryStorage.batteryPercent}%",
                        color = onBg,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = fontFamily,
                    )
                    Icon(
                        imageVector = Icons.Rounded.Storage,
                        contentDescription = null,
                        tint = muted,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (batteryStorage.batteryPercent / 100f).coerceIn(0f, 1f) },
                    color = primary,
                    trackColor = onBg.copy(alpha = 0.12f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = LocalPanelHelper.formatStorageSummary(batteryStorage),
                    color = muted,
                    fontSize = 11.5.sp,
                    fontFamily = fontFamily,
                )
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { batteryStorage.usedFraction },
                    color = onBg.copy(alpha = 0.72f),
                    trackColor = onBg.copy(alpha = 0.12f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                )
            }

            // 4. Expanded Context Apps (Morning / Workday / Evening / Night)
            if (contextApps.isNotEmpty() || activeContext != null) {
                LocalCard(onBg = onBg) {
                    val label = activeContext?.label ?: "Context"
                    CardHeader(icon = Icons.Rounded.Schedule, title = "$label Apps", primary = primary, onBg = onBg, fontFamily = fontFamily)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (contextApps.isEmpty()) {
                        Text(
                            text = "Assign apps to $label in Settings → Context Row to show them here.",
                            color = muted,
                            fontSize = 11.5.sp,
                            fontFamily = fontFamily,
                        )
                    } else {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            maxItemsInEachRow = 4,
                        ) {
                            contextApps.take(8).forEach { app ->
                                AppIconTile(
                                    app = app,
                                    theme = theme,
                                    showLabel = true,
                                    iconSizeOverride = 40.dp,
                                    onClick = { onAppClick(app) },
                                    onLongClick = { onAppLongClick(app) },
                                    modifier = Modifier.width(72.dp),
                                )
                            }
                        }
                    }
                }
            }

            // 5. Most-Used & Recently Installed
            if (mostUsedApps.isNotEmpty()) {
                LocalCard(onBg = onBg) {
                    CardHeader(icon = Icons.Rounded.Schedule, title = "Most Used", primary = primary, onBg = onBg, fontFamily = fontFamily)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        mostUsedApps.take(4).forEach { app ->
                            AppIconTile(
                                app = app,
                                theme = theme,
                                showLabel = true,
                                iconSizeOverride = 40.dp,
                                onClick = { onAppClick(app) },
                                onLongClick = { onAppLongClick(app) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            if (recentlyInstalledApps.isNotEmpty()) {
                LocalCard(onBg = onBg) {
                    CardHeader(icon = Icons.Rounded.Schedule, title = "Recently Updated / Installed", primary = primary, onBg = onBg, fontFamily = fontFamily)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        recentlyInstalledApps.take(4).forEach { app ->
                            AppIconTile(
                                app = app,
                                theme = theme,
                                showLabel = true,
                                iconSizeOverride = 40.dp,
                                onClick = { onAppClick(app) },
                                onLongClick = { onAppLongClick(app) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            // 6. Local Notes Scratchpad
            LocalCard(onBg = onBg) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    CardHeader(icon = Icons.Rounded.EditNote, title = "Scratchpad", primary = primary, onBg = onBg, fontFamily = fontFamily)
                    if (localNoteText.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Clear note",
                            tint = muted,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { onNoteChange("") },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = localNoteText,
                    onValueChange = onNoteChange,
                    placeholder = { Text("Jot a quick on-device note…", color = muted, fontSize = 12.sp) },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // 7. Auto-Folder Shortcuts
            LocalCard(onBg = onBg) {
                CardHeader(icon = Icons.Rounded.Folder, title = "Folders", primary = primary, onBg = onBg, fontFamily = fontFamily)
                Spacer(modifier = Modifier.height(8.dp))
                if (folders.isEmpty()) {
                    OutlinedButton(onClick = onAutoFolder, modifier = Modifier.fillMaxWidth()) {
                        Text("Create auto-folders by category", color = primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        folders.forEach { folder ->
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(primary.copy(alpha = 0.14f))
                                    .border(1.dp, primary.copy(alpha = 0.42f), RoundedCornerShape(14.dp))
                                    .clickable { onFolderClick(folder) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Folder,
                                    contentDescription = null,
                                    tint = primary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "${folder.name} (${folder.memberComponentKeys.size})",
                                    color = onBg,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = fontFamily,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LocalCard(
    onBg: Color,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(onBg.copy(alpha = 0.055f))
            .border(1.dp, onBg.copy(alpha = 0.09f), RoundedCornerShape(16.dp))
            .padding(12.dp),
    ) {
        content()
    }
}

@Composable
private fun CardHeader(
    icon: ImageVector,
    title: String,
    primary: Color,
    onBg: Color,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(imageVector = icon, contentDescription = null, tint = primary, modifier = Modifier.size(15.dp))
        Text(
            text = title,
            color = onBg,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = fontFamily,
        )
    }
}
