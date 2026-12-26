package com.tidyhome.launcher.ui.components

import android.appwidget.AppWidgetProviderInfo
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddBox
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tidyhome.launcher.model.LauncherTheme
import com.tidyhome.launcher.ui.theme.toComposeColor
import kotlin.math.ceil

data class WidgetProviderOption(
    val info: AppWidgetProviderInfo,
    val label: String,
    val packageName: String,
    val defaultColSpan: Int,
    val defaultRowSpan: Int,
)

@Composable
fun WidgetPickerDialog(
    theme: LauncherTheme,
    providers: List<AppWidgetProviderInfo>,
    maxColumns: Int,
    maxRows: Int,
    onPickWidget: (WidgetProviderOption) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val pm = context.packageManager
    val surface = theme.colors.surfaceHex.toComposeColor()
    val bg = theme.colors.backgroundHex.toComposeColor()
    val onBg = theme.colors.onBackgroundHex.toComposeColor()
    val muted = theme.colors.onSurfaceMutedHex.toComposeColor()
    val primary = theme.colors.primaryHex.toComposeColor()

    val options = remember(providers, maxColumns, maxRows) {
        providers.mapNotNull { info ->
            val provider = info.provider ?: return@mapNotNull null
            val label = runCatching { info.loadLabel(pm) }.getOrNull()?.ifBlank { null }
                ?: provider.shortClassName.substringAfterLast('.')
            val colSpan = ceil((info.minWidth + 30.0) / 70.0).toInt().coerceIn(1, maxColumns)
            val rowSpan = ceil((info.minHeight + 30.0) / 70.0).toInt().coerceIn(1, maxRows)
            WidgetProviderOption(
                info = info,
                label = label,
                packageName = provider.packageName,
                defaultColSpan = colSpan,
                defaultRowSpan = rowSpan,
            )
        }.sortedBy { it.label.lowercase() }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 560.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(surface)
                .border(1.dp, onBg.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
                .padding(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Add Widget",
                            color = onBg,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${options.size} available on device",
                            color = muted,
                            fontSize = 11.5.sp,
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = muted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (options.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "No AppWidgets installed on this device.",
                        color = muted,
                        fontSize = 13.sp,
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(options, key = { "${it.info.provider.flattenToShortString()}" }) { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(bg.copy(alpha = 0.55f))
                                .border(1.dp, onBg.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                                .clickable { onPickWidget(option) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddBox,
                                contentDescription = null,
                                tint = primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.label,
                                    color = onBg,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${option.defaultColSpan}×${option.defaultRowSpan} · ${option.packageName}",
                                    color = muted,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
