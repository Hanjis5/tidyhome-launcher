package com.tidyhome.launcher.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tidyhome.launcher.model.IconShapeStyle
import com.tidyhome.launcher.model.IconTintMode
import com.tidyhome.launcher.model.LauncherTheme
import com.tidyhome.launcher.model.ThemeFontFamily
import com.tidyhome.launcher.model.ThemeFontWeight

fun String.toComposeColor(fallback: Color = Color(0xFF6366F1)): Color {
    val cleaned = trim().removePrefix("#")
    val argb = when (cleaned.length) {
        6 -> ("FF$cleaned").toLongOrNull(16)
        8 -> cleaned.toLongOrNull(16)
        else -> null
    } ?: return fallback
    return Color(argb.toInt())
}

fun IconShapeStyle.toComposeShape(): Shape = when (this) {
    IconShapeStyle.CIRCLE -> CircleShape
    IconShapeStyle.SQUIRCLE -> RoundedCornerShape(percent = 34)
    IconShapeStyle.ROUNDED_SQUARE -> RoundedCornerShape(percent = 22)
    IconShapeStyle.TEARDROP -> RoundedCornerShape(
        topStart = 28.dp,
        topEnd = 28.dp,
        bottomEnd = 8.dp,
        bottomStart = 28.dp,
    )
    IconShapeStyle.SQUARE -> RoundedCornerShape(4.dp)
    else -> CustomIconMasks.shapeFor(this) ?: RoundedCornerShape(percent = 34)
}

fun ThemeFontFamily.toComposeFontFamily(): FontFamily = when (this) {
    ThemeFontFamily.SYSTEM_SANS -> FontFamily.SansSerif
    ThemeFontFamily.ROUNDED -> FontFamily.SansSerif
    ThemeFontFamily.SERIF -> FontFamily.Serif
    ThemeFontFamily.MONOSPACE -> FontFamily.Monospace
}

fun ThemeFontWeight.toComposeFontWeight(): FontWeight = when (this) {
    ThemeFontWeight.NORMAL -> FontWeight.Normal
    ThemeFontWeight.MEDIUM -> FontWeight.Medium
    ThemeFontWeight.SEMIBOLD -> FontWeight.SemiBold
    ThemeFontWeight.BOLD -> FontWeight.Bold
}

fun LauncherTheme.iconColorFilter(): ColorFilter? = when (icons.tintMode) {
    IconTintMode.ORIGINAL -> null
    IconTintMode.MONOCHROME_TINT -> {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.08f) })
    }
    IconTintMode.SUBTLE_DESATURATE -> {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.45f) })
    }
    IconTintMode.PASTEL_WASH -> {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.85f) })
    }
}

@Composable
fun TidyHomeTheme(
    theme: LauncherTheme,
    content: @Composable () -> Unit,
) {
    val bg = theme.colors.backgroundHex.toComposeColor()
    val surface = theme.colors.surfaceHex.toComposeColor()
    val primary = theme.colors.primaryHex.toComposeColor()
    val accent = theme.colors.accentHex.toComposeColor()
    val onBg = theme.colors.onBackgroundHex.toComposeColor()
    val onMuted = theme.colors.onSurfaceMutedHex.toComposeColor()

    val colorScheme = if (theme.isDark) {
        darkColorScheme(
            primary = primary,
            secondary = accent,
            background = bg,
            surface = surface,
            onBackground = onBg,
            onSurface = onBg,
            onSurfaceVariant = onMuted,
        )
    } else {
        lightColorScheme(
            primary = primary,
            secondary = accent,
            background = bg,
            surface = surface,
            onBackground = onBg,
            onSurface = onBg,
            onSurfaceVariant = onMuted,
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}
