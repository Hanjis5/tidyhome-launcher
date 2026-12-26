package com.tidyhome.launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.tidyhome.launcher.model.AppInfo
import com.tidyhome.launcher.model.DockStyle
import com.tidyhome.launcher.model.LauncherTheme
import com.tidyhome.launcher.ui.theme.toComposeColor

@Composable
fun DockBar(
    dockApps: List<AppInfo>,
    theme: LauncherTheme,
    onAppClick: (AppInfo) -> Unit,
    onAppLongClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dockBg = theme.colors.dockBackgroundHex.toComposeColor()
    val dockBorder = theme.colors.dockBorderHex.toComposeColor()
    val radius = theme.dock.cornerRadiusDp.dp
    val shape = when (theme.dock.style) {
        DockStyle.FULL_BAR -> RoundedCornerShape(topStart = radius, topEnd = radius, bottomStart = radius, bottomEnd = radius)
        else -> RoundedCornerShape(radius)
    }

    val effectiveAlpha = when (theme.dock.style) {
        DockStyle.TRANSPARENT -> 0f
        else -> theme.dock.opacity.coerceIn(0f, 1f)
    }

    val horizontalMargin = when (theme.dock.style) {
        DockStyle.FULL_BAR -> 8.dp
        else -> theme.dock.horizontalMarginDp.dp
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalMargin),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(if (effectiveAlpha > 0f) dockBg.copy(alpha = effectiveAlpha) else Color.Transparent)
                .then(
                    when (theme.dock.style) {
                        DockStyle.BORDERED_CARD -> Modifier.border(
                            width = theme.dock.borderWidthDp.coerceAtLeast(1f).dp,
                            color = dockBorder.copy(alpha = 0.85f),
                            shape = shape,
                        )
                        DockStyle.FLOATING_PILL, DockStyle.FULL_BAR -> if (theme.dock.borderWidthDp > 0f) {
                            Modifier.border(
                                width = theme.dock.borderWidthDp.dp,
                                color = dockBorder.copy(alpha = 0.35f),
                                shape = shape,
                            )
                        } else Modifier
                        DockStyle.TRANSPARENT -> Modifier
                    },
                )
                .padding(horizontal = 12.dp, vertical = theme.dock.verticalPaddingDp.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            dockApps.forEach { app ->
                AppIconTile(
                    app = app,
                    theme = theme,
                    showLabel = theme.dock.showLabels,
                    onClick = { onAppClick(app) },
                    onLongClick = { onAppLongClick(app) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
