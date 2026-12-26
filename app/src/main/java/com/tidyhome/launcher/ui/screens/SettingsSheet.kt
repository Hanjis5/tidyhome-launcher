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

@Composable
fun SettingsSheet(
    theme: LauncherTheme,
    settings: LauncherSettings,
    grid: GridDimensions,
    isDefaultLauncher: Boolean,
    hasUsageAccess: Boolean,
    pinnedCount: Int,
    widgetCount: Int,
    appCount: Int,
    pageCount: Int,
    gapCount: Int,
    onRequestDefaultLauncher: () -> Unit,
    onRequestUsageAccess: () -> Unit,
    onUpdateSettings: (LauncherSettings) -> Unit,
    onSortAndCompact: () -> Unit,
    onOpenWidgetPicker: () -> Unit,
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

            // Layout summary + Sort & Compact + Add Widget
            SectionCard(surface = surface, border = onBg.copy(alpha = 0.1f)) {
                Text(
                    text = "Home Screen Organizer",
                    color = onBg,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$appCount apps · $pinnedCount pinned · $widgetCount widget(s) · $pageCount page(s) · $gapCount gap(s)",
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

                Spacer(modifier = Modifier.height(12.dp))
                ToggleRow(
                    title = "Auto-compact on install / uninstall",
                    subtitle = "Keeps pinned favorites & widgets fixed while sorting remaining apps A–Z",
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
                    subtitle = "Displays A–Z Compact, Themes, and Settings pills in the header",
                    checked = settings.showHomeActionBar,
                    onBg = onBg,
                    muted = muted,
                    onCheckedChange = { onUpdateSettings(settings.copy(showHomeActionBar = it)) },
                )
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
                            text = "9 bundled themes · preview, apply, import, or share",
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
