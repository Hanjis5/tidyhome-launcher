package com.tidyhome.launcher.ui.screens

import android.appwidget.AppWidgetHostView
import android.os.Build
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.tidyhome.launcher.data.BundledWallpapers
import com.tidyhome.launcher.domain.GridDimensions
import com.tidyhome.launcher.domain.LayoutOrganizer
import com.tidyhome.launcher.model.AppInfo
import com.tidyhome.launcher.model.DayContext
import com.tidyhome.launcher.model.GestureSettings
import com.tidyhome.launcher.model.HomeFolder
import com.tidyhome.launcher.model.HomePlacement
import com.tidyhome.launcher.model.LauncherLayoutState
import com.tidyhome.launcher.model.LauncherTheme
import com.tidyhome.launcher.model.WidgetPlacement
import com.tidyhome.launcher.ui.components.AppIconTile
import com.tidyhome.launcher.ui.components.CroissantRoverOverlay
import com.tidyhome.launcher.ui.components.DockBar
import com.tidyhome.launcher.ui.components.FolderTile
import com.tidyhome.launcher.ui.components.Page1SearchBar
import com.tidyhome.launcher.ui.components.PageIndicator
import com.tidyhome.launcher.ui.theme.toComposeColor
import com.tidyhome.launcher.ui.theme.toComposeFontFamily
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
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
    homeResetSignal: Int = 0,
    initialPage: Int = 0,
    selectedBundledWallpaperId: String? = null,
    allAppsForSearch: List<AppInfo> = emptyList(),
    initialSearchQuery: String = "",
    mostUsedApps: List<AppInfo> = emptyList(),
    activeContextLabel: DayContext? = null,
    contextApps: List<AppInfo> = emptyList(),
    gestures: GestureSettings = GestureSettings(),
    showCroissantRover: Boolean = false,
    isScreenActive: Boolean = true,
    clockConfig: com.tidyhome.launcher.model.ClockConfig = com.tidyhome.launcher.model.ClockConfig(),
    sortMode: com.tidyhome.launcher.model.SortMode = com.tidyhome.launcher.model.SortMode.ALPHABETICAL,
    widgetViewFactory: ((WidgetPlacement) -> AppWidgetHostView?)? = null,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    onWebSearch: (String) -> Unit = {},
    onFolderClick: (HomeFolder) -> Unit = {},
    onEmptyCellLongClick: (page: Int, row: Int, col: Int) -> Unit = { _, _, _ -> },
    onDoubleTapEmptySpace: () -> Unit = {},
    onSwipeDownNotifications: () -> Unit = {},
    onWidgetManageClick: (WidgetPlacement) -> Unit = {},
    onOpenDrawer: () -> Unit,
    onSortAndCompact: () -> Unit,
    onChangeSortMode: (com.tidyhome.launcher.model.SortMode) -> Unit = {},
    onOpenThemes: () -> Unit,
    onOpenSettings: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onDismissDefaultBanner: () -> Unit,
    leftPanelConfig: com.tidyhome.launcher.model.LeftPanelConfig = com.tidyhome.launcher.model.LeftPanelConfig(),
    onOpenLeftPanelApp: () -> Unit = {},
    onAddLeftPanelWidget: () -> Unit = {},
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
    var searchQuery by remember { mutableStateOf(initialSearchQuery) }

    val hasLeftWidgetPage = leftPanelConfig.mode == com.tidyhome.launcher.model.LeftPanelMode.WIDGET_PAGE
    val leftPageOffset = if (hasLeftWidgetPage) 1 else 0
    val homePageCount = layout.totalPages.coerceAtLeast(1)
    val pageCount = homePageCount + leftPageOffset
    val safeInitial = (initialPage + leftPageOffset).coerceIn(0, (pageCount - 1).coerceAtLeast(0))
    val pagerState = rememberPagerState(initialPage = safeInitial, pageCount = { pageCount })
    val isMainPage1 = pagerState.currentPage == leftPageOffset

    // Home button fix: pressing Home inside the launcher always returns to main page 1 and clears search
    LaunchedEffect(homeResetSignal, leftPageOffset) {
        if (homeResetSignal > 0) {
            searchQuery = ""
            if (pagerState.currentPage != leftPageOffset) {
                pagerState.animateScrollToPage(leftPageOffset)
            }
        }
    }

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(clockConfig.showSeconds, clockTextOverride) {
        if (clockTextOverride == null) {
            while (true) {
                now = LocalDateTime.now()
                kotlinx.coroutines.delay(if (clockConfig.showSeconds) 1000L else 15000L)
            }
        }
    }
    val clockPattern = remember(clockConfig.use24Hour, clockConfig.showSeconds) {
        when {
            clockConfig.use24Hour && clockConfig.showSeconds -> "HH:mm:ss"
            clockConfig.use24Hour -> "HH:mm"
            clockConfig.showSeconds -> "h:mm:ss"
            else -> "h:mm"
        }
    }
    val clockText = clockTextOverride ?: remember(now, clockPattern) {
        now.format(DateTimeFormatter.ofPattern(clockPattern, Locale.getDefault()))
    }
    val dateText = dateTextOverride ?: remember(now, clockConfig.dateFormat) {
        now.format(DateTimeFormatter.ofPattern(clockConfig.dateFormat.pattern, Locale.getDefault()))
    }

    val placementsByPage: Map<Int, Map<Pair<Int, Int>, HomePlacement>> = remember(layout.placements) {
        layout.placements
            .groupBy { it.page }
            .mapValues { (_, list) -> list.associateBy { it.row to it.col } }
    }

    val foldersByPage: Map<Int, Map<Pair<Int, Int>, HomeFolder>> = remember(layout.folders) {
        layout.folders
            .groupBy { it.page }
            .mapValues { (_, list) -> list.associateBy { it.row to it.col } }
    }

    val widgetsByPage: Map<Int, List<WidgetPlacement>> = remember(layout.widgets) {
        layout.widgets.groupBy { it.page }
    }

    val reservedCells = remember(layout.widgets, grid) {
        LayoutOrganizer.reservedWidgetCells(layout.widgets, grid)
    }

    val dockApps = remember(layout.dockItems, appsByKey) {
        layout.dockItems
            .sortedBy { it.slot }
            .mapNotNull { appsByKey[it.componentKey] }
    }

    val bundledWallpaper = remember(selectedBundledWallpaperId) {
        BundledWallpapers.byId(selectedBundledWallpaperId)
    }

    val searchableApps = remember(allAppsForSearch, appsByKey) {
        if (allAppsForSearch.isNotEmpty()) allAppsForSearch
        else LayoutOrganizer.sortAppsAlphabetically(appsByKey.values.toList())
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(gestures.swipeDownNotifications) {
                var cumulativeDrag = 0f
                detectVerticalDragGestures(
                    onDragStart = { cumulativeDrag = 0f },
                    onDragEnd = {
                        when {
                            cumulativeDrag < -72f -> onOpenDrawer()
                            cumulativeDrag > 96f && gestures.swipeDownNotifications -> onSwipeDownNotifications()
                        }
                        cumulativeDrag = 0f
                    },
                    onVerticalDrag = { _, dragAmount ->
                        cumulativeDrag += dragAmount
                    },
                )
            },
    ) {
        // Wallpaper backdrop: user-chosen bundled background > live system wallpaper > solid theme gradient
        val backdropModifier = Modifier
            .fillMaxSize()
            .then(
                if (theme.wallpaper.homeBlurRadiusDp > 0f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Modifier.blur(theme.wallpaper.homeBlurRadiusDp.dp)
                } else Modifier,
            )

        if (bundledWallpaper != null) {
            Image(
                painter = painterResource(id = bundledWallpaper.drawableRes),
                contentDescription = bundledWallpaper.name,
                contentScale = ContentScale.Crop,
                modifier = backdropModifier,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(tintColor.copy(alpha = (theme.wallpaper.tintAlpha * 0.42f).coerceIn(0f, 0.55f))),
            )
        } else if (theme.wallpaper.useSystemWallpaper) {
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
            val showHeader = (theme.pageLayout.showHeaderClock && (clockConfig.showClock || clockConfig.showDate))
            if (showHeader || showActionBar) {
                val clockAlign = when (clockConfig.alignment) {
                    com.tidyhome.launcher.model.ClockAlignment.LEFT -> Alignment.Start
                    com.tidyhome.launcher.model.ClockAlignment.CENTER -> Alignment.CenterHorizontally
                    com.tidyhome.launcher.model.ClockAlignment.RIGHT -> Alignment.End
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = theme.grid.pageHorizontalPaddingDp.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (showHeader) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = clockAlign,
                        ) {
                            if (clockConfig.showClock) {
                                Text(
                                    text = clockText,
                                    color = onBg,
                                    fontSize = (theme.typography.headerSizeSp * clockConfig.size.scaleFactor).sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = fontFamily,
                                )
                            }
                            if (clockConfig.showDate) {
                                Text(
                                    text = dateText,
                                    color = muted,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = fontFamily,
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    if (showActionBar) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box {
                                var showSortMenu by remember { mutableStateOf(false) }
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
                                        .clickable { showSortMenu = true }
                                        .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    val contentColor = if (gapCount > 0) {
                                        if (theme.isDark) Color(0xFF0A0F1D) else Color.White
                                    } else onBg
                                    Icon(
                                        imageVector = Icons.Rounded.SortByAlpha,
                                        contentDescription = "Choose sort order",
                                        tint = contentColor,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = if (gapCount > 0) "Compact ($gapCount)" else sortMode.shortLabel,
                                        color = contentColor,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFamily = fontFamily,
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowDropDown,
                                        contentDescription = null,
                                        tint = contentColor,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }

                                DropdownMenu(
                                    expanded = showSortMenu,
                                    onDismissRequest = { showSortMenu = false },
                                    modifier = Modifier.background(surface),
                                ) {
                                    com.tidyhome.launcher.model.SortMode.entries.forEach { mode ->
                                        val isSelected = mode == sortMode
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = mode.displayLabel,
                                                    color = if (isSelected) primary else onBg,
                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                    fontFamily = fontFamily,
                                                )
                                            },
                                            trailingIcon = if (isSelected) {
                                                {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = "Selected",
                                                        tint = primary,
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                }
                                            } else null,
                                            onClick = {
                                                showSortMenu = false
                                                if (mode != sortMode) {
                                                    onChangeSortMode(mode)
                                                } else {
                                                    onSortAndCompact()
                                                }
                                            },
                                        )
                                    }
                                }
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

            // Persistent on-device search bar on page 1 (styled by theme.searchBar)
            if (isMainPage1) {
                Page1SearchBar(
                    theme = theme,
                    query = searchQuery,
                    allApps = searchableApps,
                    onQueryChange = { searchQuery = it },
                    onAppLaunch = { app ->
                        searchQuery = ""
                        onAppClick(app)
                    },
                    onWebSearch = { q ->
                        searchQuery = ""
                        onWebSearch(q)
                    },
                    modifier = Modifier
                        .padding(horizontal = theme.grid.pageHorizontalPaddingDp.dp)
                        .padding(bottom = 4.dp),
                )
            }

            // Home Pages HorizontalPager (index 0 is Discover-style Left Panel when WIDGET_PAGE mode is active)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .then(
                        if (leftPanelConfig.mode == com.tidyhome.launcher.model.LeftPanelMode.OPEN_APP) {
                            Modifier.pointerInput(leftPanelConfig.appPackageName, pagerState.currentPage) {
                                var dragX = 0f
                                var triggered = false
                                detectHorizontalDragGestures(
                                    onDragStart = {
                                        dragX = 0f
                                        triggered = false
                                    },
                                    onHorizontalDrag = { _, dragAmount ->
                                        if (pagerState.currentPage == 0 && dragAmount > 0f && !triggered) {
                                            dragX += dragAmount
                                            if (dragX > 110f) {
                                                triggered = true
                                                onOpenLeftPanelApp()
                                            }
                                        }
                                    },
                                )
                            }
                        } else Modifier,
                    ),
            ) { rawPageIndex ->
                if (hasLeftWidgetPage && rawPageIndex == 0) {
                    val leftWidgets = layout.widgets
                        .filter { it.page == com.tidyhome.launcher.model.LeftPanelConfig.LEFT_PANEL_PAGE }
                        .sortedBy { it.row }
                    LeftFeedWidgetPanel(
                        theme = theme,
                        widgets = leftWidgets,
                        widgetViewFactory = widgetViewFactory,
                        onAddWidget = onAddLeftPanelWidget,
                        onManageWidget = onWidgetManageClick,
                        onOpenSettings = onOpenSettings,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                horizontal = theme.grid.pageHorizontalPaddingDp.dp,
                                vertical = theme.grid.pageTopPaddingDp.dp,
                            ),
                    )
                    return@HorizontalPager
                }
                val pageIndex = rawPageIndex - leftPageOffset
                val pageMap = placementsByPage[pageIndex].orEmpty()
                val pageWidgets = widgetsByPage[pageIndex].orEmpty()
                val cardShape = RoundedCornerShape(theme.pageLayout.pageCardCornerRadiusDp.dp)

                BoxWithConstraints(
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
                    val hSpace = theme.grid.horizontalSpacingDp.dp
                    val vSpace = theme.grid.verticalSpacingDp.dp
                    val cellW = (maxWidth - hSpace * (grid.columns - 1)) / grid.columns
                    val cellH = (maxHeight - vSpace * (grid.rows - 1)) / grid.rows

                    // Layer 1: App icons + long-pressable empty slots (to add widgets)
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(vSpace),
                    ) {
                        for (row in 0 until grid.rows) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(hSpace),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                for (col in 0 until grid.columns) {
                                    val isWidgetCell = Triple(pageIndex, row, col) in reservedCells
                                    val folder = foldersByPage[pageIndex]?.get(row to col)
                                    val placement = pageMap[row to col]
                                    val app = placement?.let { appsByKey[it.componentKey] }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .then(
                                                if (!isWidgetCell && folder == null && app == null) {
                                                    Modifier.combinedClickable(
                                                        onClick = {},
                                                        onDoubleClick = if (gestures.doubleTapToLock) onDoubleTapEmptySpace else null,
                                                        onLongClick = { onEmptyCellLongClick(pageIndex, row, col) },
                                                    )
                                                } else Modifier,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (!isWidgetCell && folder != null) {
                                            val memberApps = folder.memberComponentKeys.mapNotNull { appsByKey[it] }
                                            FolderTile(
                                                folder = folder,
                                                memberApps = memberApps,
                                                theme = theme,
                                                showLabel = theme.labels.showHomeLabels,
                                                onClick = { onFolderClick(folder) },
                                                onLongClick = { onFolderClick(folder) },
                                            )
                                        } else if (!isWidgetCell && app != null && placement != null) {
                                            AppIconTile(
                                                app = app,
                                                theme = theme,
                                                showLabel = theme.labels.showHomeLabels,
                                                isPinned = placement.isPinned,
                                                onClick = { onAppClick(app) },
                                                onLongClick = { onAppLongClick(app) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Layer 2: Hosted AppWidgets spanning their reserved cells
                    pageWidgets.forEach { widget ->
                        val wWidth = cellW * widget.colSpan + hSpace * (widget.colSpan - 1)
                        val wHeight = cellH * widget.rowSpan + vSpace * (widget.rowSpan - 1)
                        val offsetX = (cellW + hSpace) * widget.col
                        val offsetY = (cellH + vSpace) * widget.row
                        val widgetShape = RoundedCornerShape(20.dp)

                        Box(
                            modifier = Modifier
                                .offset(x = offsetX, y = offsetY)
                                .width(wWidth)
                                .height(wHeight)
                                .clip(widgetShape)
                                .background(surface.copy(alpha = 0.72f))
                                .border(1.dp, onBg.copy(alpha = 0.16f), widgetShape),
                        ) {
                            val hostView = remember(widget.appWidgetId, widgetViewFactory) {
                                widgetViewFactory?.invoke(widget)
                            }
                            if (hostView != null) {
                                AndroidView(
                                    factory = { hostView },
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Widgets,
                                            contentDescription = null,
                                            tint = primary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = widget.label,
                                            color = onBg,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = fontFamily,
                                        )
                                    }
                                    Text(
                                        text = "${widget.colSpan}×${widget.rowSpan} widget · cells reserved",
                                        color = muted,
                                        fontSize = 11.sp,
                                        fontFamily = fontFamily,
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(surface.copy(alpha = 0.82f))
                                    .border(1.dp, onBg.copy(alpha = 0.18f), CircleShape)
                                    .clickable { onWidgetManageClick(widget) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "Manage widget",
                                    tint = onBg,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Optional Context Row (clock-only: Morning / Workday / Evening / Night)
            if (activeContextLabel != null && contextApps.isNotEmpty() && isMainPage1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 3.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(surface.copy(alpha = 0.60f))
                        .border(1.dp, primary.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = activeContextLabel.label.uppercase(Locale.getDefault()),
                        color = primary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 6.dp),
                    )
                    contextApps.take(4).forEach { app ->
                        AppIconTile(
                            app = app,
                            theme = theme,
                            showLabel = false,
                            iconSizeOverride = 34.dp,
                            onClick = { onAppClick(app) },
                            onLongClick = { onAppLongClick(app) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Optional Most-Used row (only shown when enabled & Usage Access granted & data available)
            if (mostUsedApps.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(surface.copy(alpha = 0.52f))
                        .border(1.dp, onBg.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Text(
                        text = "MOST",
                        color = muted,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 6.dp),
                    )
                    mostUsedApps.take(4).forEach { app ->
                        AppIconTile(
                            app = app,
                            theme = theme,
                            showLabel = false,
                            iconSizeOverride = 36.dp,
                            onClick = { onAppClick(app) },
                            onLongClick = { onAppLongClick(app) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Optional battery-friendly Croissant Rover signature patrol (off by default)
            if (showCroissantRover) {
                CroissantRoverOverlay(
                    isActive = isScreenActive,
                    modifier = Modifier.padding(horizontal = 24.dp),
                )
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

@Composable
private fun LeftFeedWidgetPanel(
    theme: LauncherTheme,
    widgets: List<WidgetPlacement>,
    widgetViewFactory: ((WidgetPlacement) -> AppWidgetHostView?)?,
    onAddWidget: () -> Unit,
    onManageWidget: (WidgetPlacement) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val surface = theme.colors.surfaceHex.toComposeColor()
    val onBg = theme.colors.onBackgroundHex.toComposeColor()
    val muted = theme.colors.onSurfaceMutedHex.toComposeColor()
    val primary = theme.colors.primaryHex.toComposeColor()
    val fontFamily = theme.typography.fontFamily.toComposeFontFamily()
    val scrollState = androidx.compose.foundation.rememberScrollState()

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(surface.copy(alpha = 0.78f))
            .border(1.dp, onBg.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Feed & Widgets",
                    color = onBg,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                )
                Text(
                    text = "Private on-device panel · left of Home",
                    color = muted,
                    fontSize = 11.5.sp,
                    fontFamily = fontFamily,
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(primary.copy(alpha = 0.18f))
                    .border(1.dp, primary.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                    .clickable { onAddWidget() }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Widgets,
                    contentDescription = "Add widget to feed",
                    tint = primary,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = "Add",
                    color = primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fontFamily,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (widgets.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(onBg.copy(alpha = 0.05f))
                        .border(1.dp, onBg.copy(alpha = 0.10f), RoundedCornerShape(20.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(32.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Your private widget feed",
                        color = onBg,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = fontFamily,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Add Calendar, Weather, Notes, or Media widgets here so they stay out of your icon grid — or switch this swipe to launch any app in Settings.",
                        color = muted,
                        fontSize = 12.5.sp,
                        fontFamily = fontFamily,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(primary)
                                .clickable { onAddWidget() }
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                        ) {
                            Text(
                                text = "Add widget",
                                color = if (theme.isDark) Color(0xFF0A0F1D) else Color.White,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = fontFamily,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, onBg.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
                                .clickable { onOpenSettings() }
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                        ) {
                            Text(
                                text = "Configure",
                                color = onBg,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = fontFamily,
                            )
                        }
                    }
                }
            } else {
                widgets.forEach { widget ->
                    val cardHeight = (widget.rowSpan * 92).coerceIn(110, 320).dp
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(cardHeight)
                            .clip(RoundedCornerShape(20.dp))
                            .background(surface.copy(alpha = 0.88f))
                            .border(1.dp, onBg.copy(alpha = 0.14f), RoundedCornerShape(20.dp)),
                    ) {
                        val hostView = remember(widget.appWidgetId, widgetViewFactory) {
                            widgetViewFactory?.invoke(widget)
                        }
                        if (hostView != null) {
                            AndroidView(
                                factory = { hostView },
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = widget.label,
                                    color = onBg,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = fontFamily,
                                )
                                Text(
                                    text = "AppWidget #${widget.appWidgetId}",
                                    color = muted,
                                    fontSize = 11.5.sp,
                                    fontFamily = fontFamily,
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(surface.copy(alpha = 0.82f))
                                .clickable { onManageWidget(widget) },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Manage ${widget.label}",
                                tint = onBg,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
