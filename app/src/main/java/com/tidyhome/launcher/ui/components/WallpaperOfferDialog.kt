package com.tidyhome.launcher.ui.components

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tidyhome.launcher.data.BundledWallpaper
import com.tidyhome.launcher.model.LauncherTheme
import com.tidyhome.launcher.ui.theme.toComposeColor
import com.tidyhome.launcher.ui.theme.toComposeFontFamily

/**
 * Non-forcing wallpaper offer dialog shown when applying a theme with a matching bundled background
 * (or tapping a background in Themes → Backgrounds).
 * "Offer, don't force" — picking "Theme only, keep my wallpaper" leaves existing wallpapers untouched.
 */
@Composable
fun WallpaperOfferDialog(
    theme: LauncherTheme,
    wallpaper: BundledWallpaper,
    isThemeApplyFlow: Boolean = false,
    onAccept: () -> Unit,
    onAcceptLockOnly: () -> Unit = onAccept,
    onAcceptBoth: () -> Unit = onAccept,
    onDecline: () -> Unit,
) {
    val surface = theme.colors.surfaceHex.toComposeColor()
    val onBg = theme.colors.onBackgroundHex.toComposeColor()
    val muted = theme.colors.onSurfaceMutedHex.toComposeColor()
    val primary = theme.colors.primaryHex.toComposeColor()
    val onPrimary = theme.colors.onPrimaryHex?.toComposeColor()
        ?: if (theme.isDark) Color(0xFF0A0F1D) else Color.White
    val fontFamily = theme.typography.fontFamily.toComposeFontFamily()

    val titleText = if (isThemeApplyFlow) "Apply ${theme.name}" else "Apply wallpaper?"
    val bodyText = if (isThemeApplyFlow) {
        "Apply matching background \"${wallpaper.name}\" to Home & Lock screen so system colors follow the theme, or keep your current wallpaper."
    } else {
        "\"${wallpaper.name}\" — choose Home, Lock screen, or Both. Your current wallpapers stay untouched if you skip."
    }
    val primaryLabel = if (isThemeApplyFlow) {
        "Apply theme + matching background (Home & Lock)"
    } else {
        "Apply to Home & Lock screen"
    }
    val declineLabel = if (isThemeApplyFlow) {
        "Theme only, keep my wallpaper"
    } else {
        "Keep current"
    }

    Dialog(
        onDismissRequest = onDecline,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(26.dp))
                .background(surface)
                .border(1.dp, onBg.copy(alpha = 0.14f), RoundedCornerShape(26.dp))
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = titleText,
                color = onBg,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = bodyText,
                color = muted,
                fontSize = 12.sp,
                fontFamily = fontFamily,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, primary.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
            ) {
                Image(
                    painter = painterResource(id = wallpaper.drawableRes),
                    contentDescription = wallpaper.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onAcceptBoth,
                colors = ButtonDefaults.buttonColors(
                    containerColor = primary,
                    contentColor = onPrimary,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = primaryLabel,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onAccept,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Home only", color = onBg, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = onAcceptLockOnly,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Lock only", color = onBg, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(
                onClick = onDecline,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(declineLabel, color = muted, fontSize = 12.sp)
            }
        }
    }
}

/**
 * Dismissible post-apply hint card teaching users the one-time Android setting
 * so system Material You colors follow the applied theme's wallpaper.
 */
@Composable
fun SystemColorsHintCard(
    theme: LauncherTheme,
    onOpenWallpaperAndStyle: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val surface = theme.colors.surfaceHex.toComposeColor()
    val onBg = theme.colors.onBackgroundHex.toComposeColor()
    val muted = theme.colors.onSurfaceMutedHex.toComposeColor()
    val primary = theme.colors.primaryHex.toComposeColor()
    val onPrimary = theme.colors.onPrimaryHex?.toComposeColor()
        ?: if (theme.isDark) Color(0xFF0A0F1D) else Color.White
    val fontFamily = theme.typography.fontFamily.toComposeFontFamily()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(surface.copy(alpha = 0.94f))
            .border(1.dp, primary.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = null,
                tint = primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "Match system colors",
                color = onBg,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(26.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss hint",
                    tint = muted,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "For system colors to match, set Wallpaper & style → Colors → Your wallpaper colors.",
            color = muted,
            fontSize = 12.sp,
            fontFamily = fontFamily,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onOpenWallpaperAndStyle,
                colors = ButtonDefaults.buttonColors(
                    containerColor = primary,
                    contentColor = onPrimary,
                ),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = "Open Wallpaper & style",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            TextButton(onClick = onDismiss) {
                Text("Got it", color = muted, fontSize = 12.sp)
            }
        }
    }
}

/**
 * Deep-links to Android / Pixel's "Wallpaper & style" screen with safe fallbacks.
 */
fun openWallpaperAndStyleSettings(context: Context): Boolean {
    val candidates = listOf(
        // Pixel / Google Wallpaper & Style picker
        Intent(Intent.ACTION_SET_WALLPAPER).setPackage("com.google.android.apps.wallpaper"),
        // Standard Android wallpaper & style chooser
        Intent(Intent.ACTION_SET_WALLPAPER),
        // Fallback to Display settings
        Intent(Settings.ACTION_DISPLAY_SETTINGS),
    )
    for (intent in candidates) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (intent.resolveActivity(context.packageManager) != null) {
            val ok = runCatching {
                context.startActivity(intent)
                true
            }.getOrDefault(false)
            if (ok) return true
        }
    }
    return false
}
