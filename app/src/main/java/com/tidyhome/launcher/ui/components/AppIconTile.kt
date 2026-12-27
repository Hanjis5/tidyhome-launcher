package com.tidyhome.launcher.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tidyhome.launcher.model.AppInfo
import com.tidyhome.launcher.model.IconTintMode
import com.tidyhome.launcher.model.LauncherTheme
import com.tidyhome.launcher.ui.theme.iconColorFilter
import com.tidyhome.launcher.ui.theme.toComposeColor
import com.tidyhome.launcher.ui.theme.toComposeFontFamily
import com.tidyhome.launcher.ui.theme.toComposeFontWeight
import com.tidyhome.launcher.ui.theme.toComposeShape
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconTile(
    app: AppInfo,
    theme: LauncherTheme,
    showLabel: Boolean,
    iconSizeOverride: Dp? = null,
    isPinned: Boolean = false,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val iconShape = theme.icons.shape.toComposeShape()
    val iconSize = iconSizeOverride ?: theme.icons.sizeDp.dp
    val tintColor = theme.icons.tintColorHex.toComposeColor()
    val primaryColor = theme.colors.primaryHex.toComposeColor()
    val containerBg = theme.icons.containerBackgroundHex.toComposeColor()
        .copy(alpha = theme.icons.containerBackgroundAlpha.coerceIn(0f, 1f))
    val borderColor = theme.icons.borderColorHex.toComposeColor()
    val colorFilter = remember(theme.icons.tintMode) { theme.iconColorFilter() }

    val labelColor = theme.colors.onBackgroundHex.toComposeColor()
    val fontFamily = theme.typography.fontFamily.toComposeFontFamily()
    val fontWeight = theme.typography.labelWeight.toComposeFontWeight()
    val displayLabel = remember(app.label, theme.labels.uppercase) {
        if (theme.labels.uppercase) app.label.uppercase(Locale.getDefault()) else app.label
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(modifier = Modifier.size(iconSize)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(iconShape)
                    .background(containerBg)
                    .then(
                        if (theme.icons.borderWidthDp > 0f) {
                            Modifier.border(
                                width = theme.icons.borderWidthDp.dp,
                                color = borderColor.copy(alpha = 0.7f),
                                shape = iconShape,
                            )
                        } else Modifier,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (theme.icons.themedIcons && app.monochromeIcon != null && !app.monochromeIcon.isRecycled) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(theme.colors.surfaceHex.toComposeColor().copy(alpha = 0.92f))
                            .padding(iconSize * 0.14f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            bitmap = app.monochromeIcon.asImageBitmap(),
                            contentDescription = app.label,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit,
                            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(primaryColor),
                        )
                    }
                } else if (app.icon != null && !app.icon.isRecycled) {
                    val effectiveFilter = if (theme.icons.themedIcons) {
                        remember(primaryColor) {
                            androidx.compose.ui.graphics.ColorFilter.colorMatrix(
                                androidx.compose.ui.graphics.ColorMatrix().apply { setToSaturation(0.15f) },
                            )
                        }
                    } else colorFilter
                    Image(
                        bitmap = app.icon.asImageBitmap(),
                        contentDescription = app.label,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        colorFilter = effectiveFilter,
                    )
                    if (theme.icons.themedIcons) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(primaryColor.copy(alpha = 0.22f)),
                        )
                    }
                } else {
                    val baseColor = Color(app.accentColorArgb)
                    val endColor = Color(
                        red = (baseColor.red * 0.65f).coerceIn(0f, 1f),
                        green = (baseColor.green * 0.65f).coerceIn(0f, 1f),
                        blue = (baseColor.blue * 0.92f).coerceIn(0f, 1f),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                if (theme.icons.themedIcons || theme.icons.tintMode == IconTintMode.MONOCHROME_TINT) {
                                    Brush.linearGradient(
                                        listOf(
                                            theme.colors.surfaceHex.toComposeColor().copy(alpha = 0.95f),
                                            primaryColor.copy(alpha = 0.24f),
                                        ),
                                    )
                                } else {
                                    Brush.linearGradient(listOf(baseColor, endColor))
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        val initials = app.label
                            .split(" ")
                            .filter { it.isNotBlank() }
                            .take(2)
                            .joinToString("") { it.take(1).uppercase(Locale.getDefault()) }
                            .ifBlank { "?" }
                        Text(
                            text = initials,
                            color = if (theme.icons.tintMode == IconTintMode.MONOCHROME_TINT) tintColor else Color.White,
                            fontSize = (iconSize.value * 0.34f).sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = fontFamily,
                        )
                    }
                }

                // Optional wash/tint overlay driven by theme schema
                if (theme.icons.tintMode != IconTintMode.ORIGINAL && theme.icons.tintAlpha > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                tintColor.copy(
                                    alpha = (theme.icons.tintAlpha * if (theme.icons.tintMode == IconTintMode.MONOCHROME_TINT) 0.22f else 1f)
                                        .coerceIn(0f, 0.55f),
                                ),
                            ),
                    )
                }
            }

            if (isPinned) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(17.dp)
                        .clip(CircleShape)
                        .background(primaryColor)
                        .border(1.dp, if (theme.isDark) Color(0xFF0A0F1D) else Color.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = "Pinned to page 1",
                        tint = if (theme.isDark) Color(0xFF0A0F1D) else Color.White,
                        modifier = Modifier.size(10.dp),
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = displayLabel,
                modifier = Modifier.widthIn(max = iconSize + 18.dp),
                color = labelColor,
                maxLines = theme.labels.maxLines.coerceIn(1, 2),
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontSize = theme.typography.labelSizeSp.sp,
                    fontWeight = fontWeight,
                    letterSpacing = theme.typography.labelLetterSpacingSp.sp,
                    shadow = if (theme.labels.shadowEnabled) {
                        Shadow(
                            color = Color.Black.copy(alpha = 0.65f),
                            offset = Offset(0f, 1.5f),
                            blurRadius = 4f,
                        )
                    } else null,
                ),
            )
        }
    }
}
