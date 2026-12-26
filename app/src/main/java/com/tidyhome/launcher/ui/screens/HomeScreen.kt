package com.tidyhome.launcher.ui.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tidyhome.launcher.domain.GridDimensions
import com.tidyhome.launcher.model.AppInfo
import com.tidyhome.launcher.model.HomePlacement
import com.tidyhome.launcher.model.LauncherLayoutState
import com.tidyhome.launcher.model.LauncherTheme
import com.tidyhome.launcher.ui.components.AppIconTile
import com.tidyhome.launcher.ui.components.DockBar
import com.tidyhome.launcher.ui.components.PageIndicator
import com.tidyhome.launcher.ui.theme.toComposeColor
import com.tidyhome.launcher.ui.theme.toComposeFontFamily
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    theme: LauncherTheme,
    layout: LauncherLayoutState,
    grid: GridDimensions,
    appsByKey: Map<String, AppInfo>,
    isDefaultLauncher: Boolean,
    showDefaultBanner: Boolean,
    showActionBar: Boolean,
    gapCount: Int,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    onOpenDrawer: () -> Unit,
    onSortAndCompact: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenSettings: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onDismissDefaultBanner: () -> Unit,
    clockTextOverride: String? = null,
    dateTextOverride: String? = null,
    modifier: Modifier = Modifier,
) {
    val bgStart = theme.colors.backgroundHex.toComposeColor()
    val bgEnd = theme.colors.backgroundGradientEndHex.toComposeColor()
    val tintColor = theme.wallpaper.tintColorHex.toComposeColor()
    val onBg = theme.colors.onBackgroundHex.toComposeColor()
    val muted = theme.colors.onSurfaceMutedHex.toComposeColor()
    val primary = theme.colors.primaryHex.toComposeColor()
    val surface = theme.colors.surfaceHex.toComposeColor()
    val fontFamily = theme.typography.fontFamily.toComposeFontFamily()

    val pageCount = layout.totalPages.coerceAtLeast(1)
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pageCount })

    val now = remember { LocalDateTime.now() }
    val clockText = clockTextOverride ?: remember(now) {
        now.format(DateTimeFormatter.ofPattern("h:mm", Locale.getDefault()))
    }
    val dateText = dateTextOverride ?: remember(now) {
        now.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
    }

    val placementsByPage: Map<Int, Map<Pair<Int, Int>, HomePlacement>> = remember(layout.placements) {
        layout.placements
            .groupBy { it.page }
            .mapValues { (_, list) -> list.associateBy { it.row to it.col } }
    }

    val dockApps = remember(layout.dockItems, appsByKey) {
        layout.dockItems
            .sortedBy { it.slot }
            .mapNotNull { appsByKey[it.componentKey] }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                var cumulativeDrag = 0f
                detectVerticalDragGestures(
                    onDragStart = { cumulativeDrag = 0f },
                    onDragEnd = {
                        if (cumulativeDrag < -72f) {
                            onOpenDrawer()
                        }
                        cumulativeDrag = 0f
                    },
                    onVerticalDrag = { _, dragAmount ->
                        cumulativeDrag += dragAmount
                    },
                )
            },
    ) {
        // Wallpaper backdrop tint or solid theme gradient
        val backdropModifier = Modifier
            .fillMaxSize()
            .then(
                if (theme.wallpaper.homeBlurRadiusDp > 0f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Modifier.blur(theme.wallpaper.homeBlurRadiusDp.dp)
                } else Modifier,
            )

        if (theme.wallpaper.useSystemWallpaper) {
            Box(
                modifier = backdropModifier.background(
                    tintColor.copy(alpha = theme.wallpaper.tintAlpha.coerceIn(0f, 0.92f)),
                ),
            )
        } else {
            Box(
                modifier = backdropModifier.background(
                    Brush.verticalGradient(colors = listOf(bgStart, bgEnd)),
                ),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(top = 8.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Non-intrusive banner if not yet default launcher
            if (!isDefaultLauncher && showDefaultBanner) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(surface.copy(alpha = 0.90f))
                        .border(1.dp, primary.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        .clickable { onRequestDefaultLauncher() }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesomeMosaic,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Set TidyHome as default",
                            color = onBg,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = fontFamily,
                        )
                        Text(
                            text = "Tap to switch your home screen",
                            color = muted,
                            fontSize = 11.sp,
                            fontFamily = fontFamily,
                        )
                    }
                    IconButton(
                        onClick = onDismissDefaultBanner,
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss",
                            tint = muted,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            // Header clock + quick actions
            if (theme.pageLayout.showHeaderClock || showActionBar) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = theme.grid.pageHorizontalPaddingDp.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (theme.pageLayout.showHeaderClock) {
                        Column {
                            Text(
                                text = clockText,
                                color = onBg,
                                fontSize = (theme.typography.headerSizeSp * 1.45f).sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = fontFamily,
                            )
                            Text(
                                text = dateText,
                                color = muted,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = fontFamily,
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    if (showActionBar) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            // One-tap Sort A–Z & Compact pill
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        if (gapCount > 0) primary.copy(alpha = 0.92f)
                                        else surface.copy(alpha = 0.72f),
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (gapCount > 0) primary else onBg.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(20.dp),
                                    )
                                    .clickable { onSortAndCompact() }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val contentColor = if (gapCount > 0) {
                                    if (theme.isDark) Color(0xFF0A0F1D) else Color.White
                                } else onBg
                                Icon(
                                    imageVector = Icons.Rounded.SortByAlpha,
                                    contentDescription = "Sort A–Z & Compact",
                                    tint = contentColor,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (gapCount > 0) "Compact ($gapCount)" else "A–Z",
                                    color = contentColor,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = fontFamily,
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(surface.copy(alpha = 0.72f))
                                    .border(1.dp, onBg.copy(alpha = 0.14f), CircleShape)
                                    .clickable { onOpenThemes() },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = "Theme library",
                                    tint = onBg,
                                    modifier = Modifier.size(17.dp),
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(surface.copy(alpha = 0.72f))
                                    .border(1.dp, onBg.copy(alpha = 0.14f), CircleShape)
                                    .clickable { onOpenSettings() },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "Settings",
                                    tint = onBg,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Home Pages HorizontalPager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) { pageIndex ->
                val pageMap = placementsByPage[pageIndex].orEmpty()
                val cardShape = RoundedCornerShape(theme.pageLayout.pageCardCornerRadiusDp.dp)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            horizontal = theme.grid.pageHorizontalPaddingDp.dp,
                            vertical = theme.grid.pageTopPaddingDp.dp,
                        )
                        .clip(cardShape)
                        .background(
                            if (theme.pageLayout.pageCardBackgroundAlpha > 0f) {
                                surface.copy(alpha = theme.pageLayout.pageCardBackgroundAlpha.coerceIn(0f, 0.85f))
                            } else Color.Transparent,
                        )
                        .padding(
                            horizontal = if (theme.pageLayout.pageCardBackgroundAlpha > 0f) 8.dp else 0.dp,
                            vertical = if (theme.pageLayout.pageCardBackgroundAlpha > 0f) 8.dp else 0.dp,
                        ),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(theme.grid.verticalSpacingDp.dp),
                    ) {
                        for (row in 0 until grid.rows) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(theme.grid.horizontalSpacingDp.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                for (col in 0 until grid.columns) {
                                    val placement = pageMap[row to col]
                                    val app = placement?.let { appsByKey[it.componentKey] }
                                    Box(
                                        modifier = Modifier.weight(1f),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (app != null) {
                                            AppIconTile(
                                                app = app,
                                                theme = theme,
                                                showLabel = theme.labels.showHomeLabels,
                                                onClick = { onAppClick(app) },
                                                onLongClick = { onAppLongClick(app) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Swipe-up handle + Page indicator
            Row(
                modifier = Modifier
                    .clickable { onOpenDrawer() }
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = "Open app drawer",
                    tint = muted.copy(alpha = 0.85f),
                    modifier = Modifier.size(16.dp),
                )
                PageIndicator(
                    pageCount = pageCount,
                    currentPage = pagerState.currentPage.coerceIn(0, (pageCount - 1).coerceAtLeast(0)),
                    theme = theme,
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = null,
                    tint = muted.copy(alpha = 0.85f),
                    modifier = Modifier.size(16.dp),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Pinned Dock
            if (dockApps.isNotEmpty()) {
                DockBar(
                    dockApps = dockApps,
                    theme = theme,
                    onAppClick = onAppClick,
                    onAppLongClick = onAppLongClick,
                )
            }
        }
    }
}
