package com.tidyhome.launcher.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CallSplit
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MergeType
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.tidyhome.launcher.model.AppInfo
import com.tidyhome.launcher.model.HomeFolder
import com.tidyhome.launcher.model.LauncherTheme
import com.tidyhome.launcher.ui.theme.toComposeColor
import com.tidyhome.launcher.ui.theme.toComposeFontFamily
import com.tidyhome.launcher.ui.theme.toComposeFontWeight
import com.tidyhome.launcher.ui.theme.toComposeShape
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderTile(
    folder: HomeFolder,
    memberApps: List<AppInfo>,
    theme: LauncherTheme,
    showLabel: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val iconShape = theme.icons.shape.toComposeShape()
    val iconSize = theme.icons.sizeDp.dp
    val surface = theme.colors.surfaceHex.toComposeColor()
    val primary = theme.colors.primaryHex.toComposeColor()
    val labelColor = theme.colors.onBackgroundHex.toComposeColor()
    val fontFamily = theme.typography.fontFamily.toComposeFontFamily()
    val fontWeight = theme.typography.labelWeight.toComposeFontWeight()
    val displayLabel = if (theme.labels.uppercase) folder.name.uppercase(Locale.getDefault()) else folder.name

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
        Box(
            modifier = Modifier
                .size(iconSize)
                .clip(iconShape)
                .background(surface.copy(alpha = 0.85f))
                .border(1.dp, primary.copy(alpha = 0.45f), iconShape)
                .padding(6.dp),
            contentAlignment = Alignment.Center,
        ) {
            val preview = memberApps.take(4)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (r in 0..1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (c in 0..1) {
                            val app = preview.getOrNull(r * 2 + c)
                            Box(
                                modifier = Modifier
                                    .size((iconSize.value * 0.32f).dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(
                                        if (app != null) Color(app.accentColorArgb)
                                        else Color.White.copy(alpha = 0.08f),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (app != null) {
                                    Text(
                                        text = app.label.take(1).uppercase(Locale.getDefault()),
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = displayLabel,
                modifier = Modifier.widthIn(max = iconSize + 18.dp),
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontSize = theme.typography.labelSizeSp.sp,
                    fontWeight = fontWeight,
                    letterSpacing = theme.typography.labelLetterSpacingSp.sp,
                ),
            )
        }
    }
}

@Composable
fun FolderDialog(
    folder: HomeFolder,
    memberApps: List<AppInfo>,
    otherFolders: List<HomeFolder>,
    theme: LauncherTheme,
    onLaunchApp: (AppInfo) -> Unit,
    onRemoveApp: (AppInfo) -> Unit,
    onRenameFolder: (String) -> Unit,
    onMergeInto: (targetFolderId: String) -> Unit,
    onSplitFolder: () -> Unit,
    onDismiss: () -> Unit,
) {
    val surface = theme.colors.surfaceHex.toComposeColor()
    val onBg = theme.colors.onBackgroundHex.toComposeColor()
    val muted = theme.colors.onSurfaceMutedHex.toComposeColor()
    val primary = theme.colors.primaryHex.toComposeColor()

    var showRenameDialog by remember { mutableStateOf(false) }
    var showMergeDialog by remember { mutableStateOf(false) }
    var renameText by remember(folder.name) { mutableStateOf(folder.name) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(26.dp))
                .background(surface)
                .border(1.dp, onBg.copy(alpha = 0.14f), RoundedCornerShape(26.dp))
                .padding(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = folder.name,
                        color = onBg,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${memberApps.size} apps · tap to launch or remove below",
                        color = muted,
                        fontSize = 11.5.sp,
                    )
                }
                IconButton(onClick = { showRenameDialog = true }) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Rename folder", tint = primary)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = muted)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(memberApps, key = { it.componentKey }) { app ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AppIconTile(
                            app = app,
                            theme = theme,
                            showLabel = true,
                            iconSizeOverride = 48.dp,
                            onClick = {
                                onLaunchApp(app)
                                onDismiss()
                            },
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onRemoveApp(app) }
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RemoveCircleOutline,
                                contentDescription = "Remove from folder",
                                tint = muted,
                                modifier = Modifier.size(12.dp),
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Pull out", color = muted, fontSize = 10.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (otherFolders.isNotEmpty()) {
                    OutlinedButton(
                        onClick = { showMergeDialog = true },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.MergeType, contentDescription = null, tint = onBg, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Merge", color = onBg, fontSize = 12.sp)
                    }
                }
                OutlinedButton(
                    onClick = {
                        onSplitFolder()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.CallSplit, contentDescription = null, tint = onBg, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Split / Ungroup", color = onBg, fontSize = 12.sp)
                }
            }
        }
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Rename Folder") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    label = { Text("Folder name") },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRenameFolder(renameText)
                        showRenameDialog = false
                    },
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showMergeDialog) {
        AlertDialog(
            onDismissRequest = { showMergeDialog = false },
            title = { Text("Merge \"${folder.name}\" into…") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    otherFolders.forEach { target ->
                        TextButton(
                            onClick = {
                                onMergeInto(target.id)
                                showMergeDialog = false
                                onDismiss()
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("${target.name} (${target.memberComponentKeys.size} apps)")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMergeDialog = false }) { Text("Cancel") }
            },
        )
    }
}
