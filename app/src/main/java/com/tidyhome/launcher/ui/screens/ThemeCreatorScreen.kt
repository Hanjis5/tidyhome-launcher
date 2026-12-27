package com.tidyhome.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tidyhome.launcher.model.AppInfo
import com.tidyhome.launcher.model.DockStyle
import com.tidyhome.launcher.model.IconShapeStyle
import com.tidyhome.launcher.model.LauncherTheme
import com.tidyhome.launcher.model.SearchBarStyle
import com.tidyhome.launcher.ui.components.AppIconTile
import com.tidyhome.launcher.ui.components.DockBar
import com.tidyhome.launcher.ui.components.PageIndicator
import com.tidyhome.launcher.ui.theme.toComposeColor
import com.tidyhome.launcher.ui.theme.toComposeFontFamily

/**
 * In-app Theme Creator with live mini home-screen preview.
 * Always saves as a new user theme copy — bundled originals are never mutated.
 */
@Composable
fun ThemeCreatorScreen(
    baseTheme: LauncherTheme,
    sampleApps: List<AppInfo>,
    onSaveTheme: (LauncherTheme) -> Unit,
    onExportTheme: (LauncherTheme) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var draft by remember(baseTheme.id) {
        mutableStateOf(
            baseTheme.copy(
                id = "custom-${System.currentTimeMillis() % 100000}",
                name = "${baseTheme.name} Remix",
                author = "You",
                category = "Custom",
                schemaVersion = LauncherTheme.CURRENT_SCHEMA_VERSION,
            ),
        )
    }

    val hostBg = Color(0xFF0A0F1D)
    val hostSurface = Color(0xFF151C32)
    val hostText = Color(0xFFF8FAFC)
    val hostMuted = Color(0xFF94A3B8)

    val primarySwatches = listOf("#F5A623", "#818CF8", "#2EC4B6", "#FF6B6B", "#6EE7B7", "#FFE600", "#38BDF8", "#EC4899")
    val bgSwatches = listOf("#0B1026", "#0A0F1D", "#111113", "#0D1F18", "#24112E", "#F8F6F1", "#F4EBD0", "#000000")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(hostBg),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "Theme Creator",
                        color = hostText,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Saves as a copy · bundled themes never modified",
                        color = hostMuted,
                        fontSize = 11.5.sp,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(hostSurface)
                        .clickable { onDismiss() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close creator", tint = hostText, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Live Mock Home Screen Preview
            val bgStart = draft.colors.backgroundHex.toComposeColor()
            val bgEnd = draft.colors.backgroundGradientEndHex.toComposeColor()
            val onDraft = draft.colors.onBackgroundHex.toComposeColor()
            val fontFamily = draft.typography.fontFamily.toComposeFontFamily()
            val previewHome = remember(sampleApps) { sampleApps.take(4) }
            val previewDock = remember(sampleApps) { sampleApps.drop(4).take(4).ifEmpty { sampleApps.take(4) } }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.verticalGradient(listOf(bgStart, bgEnd)))
                    .border(1.dp, draft.colors.primaryHex.toComposeColor().copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                    .padding(12.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "4:12",
                            color = onDraft,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily,
                        )
                        Text(
                            text = "${draft.icons.shape.name} · ${draft.dock.style.name}",
                            color = draft.colors.onSurfaceMutedHex.toComposeColor(),
                            fontSize = 9.5.sp,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        previewHome.forEach { app ->
                            AppIconTile(
                                app = app,
                                theme = draft,
                                showLabel = draft.labels.showHomeLabels,
                                iconSizeOverride = 42.dp,
                                onClick = {},
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        PageIndicator(pageCount = 2, currentPage = 0, theme = draft)
                        Spacer(modifier = Modifier.height(4.dp))
                        DockBar(
                            dockApps = previewDock,
                            theme = draft,
                            onAppClick = {},
                            onAppLongClick = {},
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Scrollable Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = draft.name,
                    onValueChange = { draft = draft.copy(name = it) },
                    label = { Text("Theme name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                CreatorSection("Primary Color", hostSurface, hostText) {
                    SwatchRow(
                        colors = primarySwatches,
                        selected = draft.colors.primaryHex,
                        onSelect = { hex ->
                            draft = draft.copy(
                                colors = draft.colors.copy(primaryHex = hex, indicatorActiveHex = hex),
                            )
                        },
                    )
                }

                CreatorSection("Background Color", hostSurface, hostText) {
                    SwatchRow(
                        colors = bgSwatches,
                        selected = draft.colors.backgroundHex,
                        onSelect = { hex ->
                            val isLight = hex == "#F8F6F1" || hex == "#F4EBD0"
                            draft = draft.copy(
                                isDark = !isLight,
                                colors = draft.colors.copy(
                                    backgroundHex = hex,
                                    backgroundGradientEndHex = hex,
                                    onBackgroundHex = if (isLight) "#1E293B" else "#F8FAFC",
                                    onSurfaceMutedHex = if (isLight) "#64748B" else "#94A3B8",
                                ),
                                wallpaper = draft.wallpaper.copy(tintColorHex = hex),
                            )
                        },
                    )
                }

                CreatorSection("Icon Shape", hostSurface, hostText) {
                    ChipStrip(
                        options = IconShapeStyle.entries.map { it to it.name.replace("_", " ") },
                        selected = draft.icons.shape,
                        accent = draft.colors.primaryHex.toComposeColor(),
                        onSelect = { draft = draft.copy(icons = draft.icons.copy(shape = it)) },
                    )
                }

                CreatorSection("Dock Style", hostSurface, hostText) {
                    ChipStrip(
                        options = DockStyle.entries.map { it to it.name.replace("_", " ") },
                        selected = draft.dock.style,
                        accent = draft.colors.primaryHex.toComposeColor(),
                        onSelect = { draft = draft.copy(dock = draft.dock.copy(style = it)) },
                    )
                }

                CreatorSection("Search Bar Style", hostSurface, hostText) {
                    ChipStrip(
                        options = SearchBarStyle.entries.map { it to it.name },
                        selected = draft.searchBar.style,
                        accent = draft.colors.primaryHex.toComposeColor(),
                        onSelect = { draft = draft.copy(searchBar = draft.searchBar.copy(style = it)) },
                    )
                }

                CreatorSection("Labels & Spacing", hostSurface, hostText) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Show home labels", color = hostText, fontSize = 13.sp)
                        Switch(
                            checked = draft.labels.showHomeLabels,
                            onCheckedChange = { draft = draft.copy(labels = draft.labels.copy(showHomeLabels = it)) },
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Uppercase labels", color = hostText, fontSize = 13.sp)
                        Switch(
                            checked = draft.labels.uppercase,
                            onCheckedChange = { draft = draft.copy(labels = draft.labels.copy(uppercase = it)) },
                        )
                    }
                    Text("Wallpaper tint: ${(draft.wallpaper.tintAlpha * 100).toInt()}%", color = hostMuted, fontSize = 12.sp)
                    Slider(
                        value = draft.wallpaper.tintAlpha,
                        onValueChange = { draft = draft.copy(wallpaper = draft.wallpaper.copy(tintAlpha = it)) },
                        valueRange = 0f..1f,
                    )
                    Text("Grid spacing: ${draft.grid.horizontalSpacingDp.toInt()}dp", color = hostMuted, fontSize = 12.sp)
                    Slider(
                        value = draft.grid.horizontalSpacingDp,
                        onValueChange = {
                            draft = draft.copy(
                                grid = draft.grid.copy(horizontalSpacingDp = it, verticalSpacingDp = (it + 4f).coerceAtMost(28f)),
                            )
                        },
                        valueRange = 6f..22f,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Save & Share actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { onExportTheme(draft) },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = hostText, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export JSON", color = hostText, fontSize = 12.5.sp)
                }
                Button(
                    onClick = {
                        onSaveTheme(draft)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = draft.colors.primaryHex.toComposeColor(),
                        contentColor = if (draft.isDark) Color(0xFF0A0F1D) else Color.White,
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Copy", fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                }
            }
        }
    }
}

@Composable
private fun CreatorSection(
    title: String,
    surface: Color,
    textColor: Color,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(surface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(text = title, color = textColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        content()
    }
}

@Composable
private fun SwatchRow(
    colors: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        colors.forEach { hex ->
            val isSelected = hex.equals(selected, ignoreCase = true)
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(hex.toComposeColor())
                    .border(
                        width = if (isSelected) 3.dp else 1.dp,
                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.25f),
                        shape = CircleShape,
                    )
                    .clickable { onSelect(hex) },
            )
        }
    }
}

@Composable
private fun <T> ChipStrip(
    options: List<Pair<T, String>>,
    selected: T,
    accent: Color,
    onSelect: (T) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) accent.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.06f))
                    .border(1.dp, if (isSelected) accent else Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                    .clickable { onSelect(value) }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
            ) {
                Text(
                    text = label,
                    color = if (isSelected) accent else Color(0xFFE2E8F0),
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                )
            }
        }
    }
}
