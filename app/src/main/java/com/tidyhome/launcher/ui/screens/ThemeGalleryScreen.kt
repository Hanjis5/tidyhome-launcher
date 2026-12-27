package com.tidyhome.launcher.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tidyhome.launcher.data.BundledWallpapers
import com.tidyhome.launcher.model.AppInfo
import com.tidyhome.launcher.model.IconTintMode
import com.tidyhome.launcher.model.LauncherTheme
import com.tidyhome.launcher.ui.components.AppIconTile
import com.tidyhome.launcher.ui.components.DockBar
import com.tidyhome.launcher.ui.components.PageIndicator
import com.tidyhome.launcher.ui.theme.toComposeColor
import com.tidyhome.launcher.ui.theme.toComposeFontFamily
import com.tidyhome.launcher.ui.theme.toComposeShape

@Composable
fun ThemeGalleryScreen(
    activeTheme: LauncherTheme,
    allThemes: List<LauncherTheme>,
    bundledIds: Set<String>,
    sampleApps: List<AppInfo>,
    selectedBundledWallpaperId: String? = null,
    onSelectBundledWallpaper: (String?) -> Unit = {},
    onCreateThemeClick: () -> Unit = {},
    onApplyTheme: (LauncherTheme) -> Unit,
    onExportTheme: (LauncherTheme) -> Unit,
    onImportThemeClick: () -> Unit,
    onDeleteCustomTheme: (LauncherTheme) -> Unit,
    onDismiss: () -> Unit,
    initialPreviewTheme: LauncherTheme? = null,
    initialTab: Int = 0,
    modifier: Modifier = Modifier,
) {
    var previewTheme by remember { mutableStateOf(initialPreviewTheme) }
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    val bg = activeTheme.colors.backgroundHex.toComposeColor()
    val surface = activeTheme.colors.surfaceHex.toComposeColor()
    val onBg = activeTheme.colors.onBackgroundHex.toComposeColor()
    val muted = activeTheme.colors.onSurfaceMutedHex.toComposeColor()
    val primary = activeTheme.colors.primaryHex.toComposeColor()
    val fontFamily = activeTheme.typography.fontFamily.toComposeFontFamily()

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
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (selectedTab == 0) "Theme Library" else "Backgrounds",
                        color = onBg,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily,
                    )
                    Text(
                        text = if (selectedTab == 0) "${allThemes.size} themes · shareable .tidytheme.json"
                        else "${BundledWallpapers.all.size} bundled · on-device only",
                        color = muted,
                        fontSize = 11.5.sp,
                        fontFamily = fontFamily,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(primary.copy(alpha = 0.20f))
                            .border(1.dp, primary.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                            .clickable { onCreateThemeClick() }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "+ New",
                            color = primary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily,
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(surface)
                            .border(1.dp, primary.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                            .clickable { onImportThemeClick() }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FileDownload,
                            contentDescription = "Import theme",
                            tint = primary,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Import",
                            color = onBg,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = fontFamily,
                        )
                    }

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
                            contentDescription = "Close theme gallery",
                            tint = onBg,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Segmented Tabs: Themes | Backgrounds
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(surface)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf("Themes (${allThemes.size})", "Backgrounds (${BundledWallpapers.all.size})").forEachIndexed { idx, label ->
                    val isSelected = selectedTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (isSelected) primary.copy(alpha = 0.22f) else Color.Transparent)
                            .clickable { selectedTab = idx }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) primary else muted,
                            fontSize = 12.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontFamily = fontFamily,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (selectedTab == 0) {
                // Theme Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(allThemes, key = { it.id }) { theme ->
                        val isActive = theme.id == activeTheme.id
                        val isCustom = theme.id !in bundledIds
                        ThemeCard(
                            theme = theme,
                            isActive = isActive,
                            isCustom = isCustom,
                            hostSurface = surface,
                            hostText = onBg,
                            hostMuted = muted,
                            hostPrimary = primary,
                            onPreview = { previewTheme = theme },
                            onApply = { onApplyTheme(theme) },
                        )
                    }
                }
            } else {
                // Bundled Backgrounds Grid (plus System Wallpaper option)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(surface)
                        .border(
                            width = if (selectedBundledWallpaperId == null) 2.dp else 1.dp,
                            color = if (selectedBundledWallpaperId == null) primary else muted.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(16.dp),
                        )
                        .clickable { onSelectBundledWallpaper(null) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Wallpaper,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Use phone's system wallpaper",
                            color = onBg,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = if (selectedBundledWallpaperId == null) "Active · keeps your Pixel wallpaper untouched"
                            else "Tap to switch back from bundled background",
                            color = muted,
                            fontSize = 11.sp,
                        )
                    }
                    if (selectedBundledWallpaperId == null) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Active",
                            tint = primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(BundledWallpapers.all, key = { it.id }) { wp ->
                        val isActive = wp.id == selectedBundledWallpaperId
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(surface)
                                .border(
                                    width = if (isActive) 2.dp else 1.dp,
                                    color = if (isActive) primary else muted.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(18.dp),
                                )
                                .clickable { onSelectBundledWallpaper(wp.id) }
                                .padding(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(0.72f)
                                    .clip(RoundedCornerShape(12.dp)),
                            ) {
                                Image(
                                    painter = painterResource(id = wp.drawableRes),
                                    contentDescription = wp.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                if (isActive) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Active",
                                        tint = primary,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                            .size(20.dp),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = wp.name,
                                color = onBg,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = wp.category,
                                color = muted,
                                fontSize = 10.5.sp,
                            )
                        }
                    }
                }
            }
        }

        // Live Interactive Theme Preview Dialog
        previewTheme?.let { candidate ->
            ThemeLivePreviewDialog(
                theme = candidate,
                isActive = candidate.id == activeTheme.id,
                isCustom = candidate.id !in bundledIds,
                sampleApps = sampleApps,
                onApply = {
                    onApplyTheme(candidate)
                    previewTheme = null
                },
                onExport = { onExportTheme(candidate) },
                onDelete = {
                    onDeleteCustomTheme(candidate)
                    previewTheme = null
                },
                onDismiss = { previewTheme = null },
            )
        }
    }
}

@Composable
private fun ThemeCard(
    theme: LauncherTheme,
    isActive: Boolean,
    isCustom: Boolean,
    hostSurface: Color,
    hostText: Color,
    hostMuted: Color,
    hostPrimary: Color,
    onPreview: () -> Unit,
    onApply: () -> Unit,
) {
    val bgStart = theme.colors.backgroundHex.toComposeColor()
    val bgEnd = theme.colors.backgroundGradientEndHex.toComposeColor()
    val primary = theme.colors.primaryHex.toComposeColor()
    val accent = theme.colors.accentHex.toComposeColor()
    val dockBg = theme.colors.dockBackgroundHex.toComposeColor()
    val iconShape = theme.icons.shape.toComposeShape()
    val onTheme = theme.colors.onBackgroundHex.toComposeColor()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(hostSurface)
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) hostPrimary else hostMuted.copy(alpha = 0.2f),
                shape = RoundedCornerShape(20.dp),
            )
            .clickable { onPreview() }
            .padding(10.dp),
    ) {
        // Mini home screen visual swatch
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.86f)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.verticalGradient(listOf(bgStart, bgEnd)))
                .padding(10.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Mini clock
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "9:41",
                        color = onTheme,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = theme.typography.fontFamily.toComposeFontFamily(),
                    )
                    if (isActive) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Active",
                            tint = primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                // Mini 3x2 icon grid
                val swatchColors = if (theme.icons.tintMode == IconTintMode.MONOCHROME_TINT) {
                    listOf(
                        theme.icons.tintColorHex.toComposeColor().copy(alpha = 0.4f),
                        theme.icons.tintColorHex.toComposeColor().copy(alpha = 0.3f),
                        theme.icons.tintColorHex.toComposeColor().copy(alpha = 0.45f),
                        theme.icons.tintColorHex.toComposeColor().copy(alpha = 0.25f),
                        theme.icons.tintColorHex.toComposeColor().copy(alpha = 0.38f),
                        theme.icons.tintColorHex.toComposeColor().copy(alpha = 0.32f),
                    )
                } else {
                    listOf(primary, accent, Color(0xFF10B981), Color(0xFFF59E0B), Color(0xFFEC4899), primary.copy(alpha = 0.8f))
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (r in 0..1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            for (c in 0..2) {
                                val color = swatchColors[r * 3 + c]
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(iconShape)
                                        .background(color),
                                )
                            }
                        }
                    }
                }

                // Mini dock
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(dockBg.copy(alpha = theme.dock.opacity.coerceIn(0.15f, 0.9f))),
                    contentAlignment = Alignment.Center,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(4) { i ->
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(iconShape)
                                    .background(if (i % 2 == 0) primary else accent),
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = theme.name,
                    color = hostText,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (isCustom) "Imported · ${theme.category}" else theme.category,
                    color = hostMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                )
            }

            if (!isActive) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(hostPrimary.copy(alpha = 0.16f))
                        .clickable { onApply() }
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "Apply",
                        color = hostPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeLivePreviewDialog(
    theme: LauncherTheme,
    isActive: Boolean,
    isCustom: Boolean,
    sampleApps: List<AppInfo>,
    onApply: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val bgStart = theme.colors.backgroundHex.toComposeColor()
    val bgEnd = theme.colors.backgroundGradientEndHex.toComposeColor()
    val surface = theme.colors.surfaceHex.toComposeColor()
    val primary = theme.colors.primaryHex.toComposeColor()
    val onBg = theme.colors.onBackgroundHex.toComposeColor()
    val muted = theme.colors.onSurfaceMutedHex.toComposeColor()
    val fontFamily = theme.typography.fontFamily.toComposeFontFamily()

    val previewHomeApps = remember(sampleApps) { sampleApps.take(8) }
    val previewDockApps = remember(sampleApps) { sampleApps.drop(8).take(4).ifEmpty { sampleApps.take(4) } }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(28.dp))
                .background(surface)
                .border(1.dp, onBg.copy(alpha = 0.14f), RoundedCornerShape(28.dp))
                .padding(18.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = theme.name,
                            color = onBg,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily,
                        )
                        Text(
                            text = theme.description.ifBlank { "${theme.icons.shape.name.lowercase()} icons · ${theme.dock.style.name.lowercase()} dock" },
                            color = muted,
                            fontSize = 12.sp,
                            maxLines = 2,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close preview",
                            tint = muted,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Live mini home screen using real AppIconTile, PageIndicator, and DockBar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.verticalGradient(listOf(bgStart, bgEnd)))
                        .border(1.dp, onBg.copy(alpha = 0.18f), RoundedCornerShape(24.dp))
                        .padding(14.dp),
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
                                text = "9:41",
                                color = onBg,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = fontFamily,
                            )
                            Text(
                                text = "${theme.grid.columns}×${theme.grid.rows} · ${theme.icons.shape.name}",
                                color = muted,
                                fontSize = 10.sp,
                                fontFamily = fontFamily,
                            )
                        }

                        // 2 rows x 4 columns live icons
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(theme.grid.verticalSpacingDp.coerceAtMost(16f).dp),
                        ) {
                            for (row in 0..1) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                ) {
                                    for (col in 0..3) {
                                        val app = previewHomeApps.getOrNull(row * 4 + col)
                                        Box(
                                            modifier = Modifier.weight(1f),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (app != null) {
                                                AppIconTile(
                                                    app = app,
                                                    theme = theme,
                                                    showLabel = theme.labels.showHomeLabels,
                                                    iconSizeOverride = (theme.icons.sizeDp * 0.78f).dp,
                                                    onClick = {},
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            PageIndicator(pageCount = 2, currentPage = 0, theme = theme)
                            Spacer(modifier = Modifier.height(6.dp))
                            DockBar(
                                dockApps = previewDockApps,
                                theme = theme,
                                onAppClick = {},
                                onAppLongClick = {},
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Spec summary chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val chips = listOf(
                        theme.typography.fontFamily.name.replace("_", " "),
                        theme.icons.tintMode.name.replace("_", " "),
                        theme.dock.style.name.replace("_", " "),
                    )
                    chips.forEach { label ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bgStart.copy(alpha = 0.55f))
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                color = muted,
                                fontSize = 9.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Actions: Apply + Export/Share + optional Delete
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = onExport,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            tint = onBg,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Share JSON", color = onBg, fontSize = 12.5.sp)
                    }

                    Button(
                        onClick = onApply,
                        enabled = !isActive,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primary,
                            contentColor = if (theme.isDark) Color(0xFF0A0F1D) else Color.White,
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = if (isActive) "Applied" else "Apply Theme",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                        )
                    }
                }

                if (isCustom) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onDelete() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = Color(0xFFF87171),
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Delete imported theme",
                            color = Color(0xFFF87171),
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
    }
}
