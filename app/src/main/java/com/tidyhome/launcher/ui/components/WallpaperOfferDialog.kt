package com.tidyhome.launcher.ui.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tidyhome.launcher.data.BundledWallpaper
import com.tidyhome.launcher.model.LauncherTheme
import com.tidyhome.launcher.ui.theme.toComposeColor
import com.tidyhome.launcher.ui.theme.toComposeFontFamily

/**
 * Non-forcing wallpaper offer dialog shown when applying a theme with a matching bundled background.
 * "Offer, don't force" — declining always leaves the user's current wallpaper untouched.
 */
@Composable
fun WallpaperOfferDialog(
    theme: LauncherTheme,
    wallpaper: BundledWallpaper,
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

    Dialog(
        onDismissRequest = onDecline,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.90f)
                .clip(RoundedCornerShape(26.dp))
                .background(surface)
                .border(1.dp, onBg.copy(alpha = 0.14f), RoundedCornerShape(26.dp))
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Apply wallpaper?",
                color = onBg,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = fontFamily,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "\"${wallpaper.name}\" — choose Home, Lock screen, or Both. Your current wallpapers stay untouched if you skip.",
                color = muted,
                fontSize = 12.5.sp,
                fontFamily = fontFamily,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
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
                Text("Apply to Home & Lock screen", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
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
                Text("Keep current", color = muted, fontSize = 12.sp)
            }
        }
    }
}
