package com.tidyhome.launcher.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tidyhome.launcher.model.AppInfo
import com.tidyhome.launcher.model.LauncherTheme
import com.tidyhome.launcher.model.SearchBarStyle
import com.tidyhome.launcher.ui.theme.toComposeColor
import com.tidyhome.launcher.ui.theme.toComposeFontFamily

/**
 * Persistent on-device app search bar for Page 1.
 * Styled entirely by LauncherTheme.searchBar (Schema v2).
 *
 * Still zero INTERNET permission: if no installed app matches, tapping the web search
 * option (or pressing Search on the keyboard) opens the query in the user's browser.
 */
@Composable
fun Page1SearchBar(
    theme: LauncherTheme,
    query: String,
    allApps: List<AppInfo>,
    onQueryChange: (String) -> Unit,
    onAppLaunch: (AppInfo) -> Unit,
    onWebSearch: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    if (!theme.searchBar.showOnPage1 || theme.searchBar.style == SearchBarStyle.HIDDEN) return

    val surface = theme.colors.surfaceHex.toComposeColor()
    val onBg = theme.colors.onBackgroundHex.toComposeColor()
    val muted = theme.colors.onSurfaceMutedHex.toComposeColor()
    val primary = theme.colors.primaryHex.toComposeColor()
    val fontFamily = theme.typography.fontFamily.toComposeFontFamily()

    val radius = when (theme.searchBar.style) {
        SearchBarStyle.PILL -> 28.dp
        SearchBarStyle.ROUNDED -> theme.searchBar.cornerRadiusDp.dp
        SearchBarStyle.OUTLINED -> theme.searchBar.cornerRadiusDp.coerceAtMost(14f).dp
        SearchBarStyle.MINIMAL -> 10.dp
        SearchBarStyle.HIDDEN -> 0.dp
    }
    val shape = RoundedCornerShape(radius)
    val bgColor = when (theme.searchBar.style) {
        SearchBarStyle.MINIMAL -> surface.copy(alpha = theme.searchBar.backgroundOpacity.coerceIn(0.12f, 0.45f))
        SearchBarStyle.OUTLINED -> surface.copy(alpha = theme.searchBar.backgroundOpacity.coerceIn(0.55f, 1.0f))
        else -> surface.copy(alpha = theme.searchBar.backgroundOpacity.coerceIn(0.45f, 0.96f))
    }
    val borderColor = when (theme.searchBar.style) {
        SearchBarStyle.OUTLINED -> primary.copy(alpha = 0.85f)
        SearchBarStyle.MINIMAL -> onBg.copy(alpha = 0.14f)
        else -> onBg.copy(alpha = 0.16f)
    }

    val trimmed = query.trim()
    val filtered = remember(trimmed, allApps) {
        if (trimmed.isEmpty()) emptyList()
        else allApps.filter {
            it.label.contains(trimmed, ignoreCase = true) ||
                it.packageName.contains(trimmed, ignoreCase = true)
        }.take(6)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(bgColor)
                .border(theme.searchBar.borderWidthDp.dp, borderColor, shape)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search apps or web",
                tint = if (theme.searchBar.style == SearchBarStyle.OUTLINED) primary else muted,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search apps or web…",
                        color = muted,
                        fontSize = 13.5.sp,
                        fontFamily = fontFamily,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    cursorBrush = SolidColor(primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (trimmed.isNotEmpty()) {
                                if (filtered.isNotEmpty()) {
                                    onAppLaunch(filtered.first())
                                } else {
                                    onWebSearch(trimmed)
                                }
                            }
                        },
                    ),
                    textStyle = TextStyle(
                        color = onBg,
                        fontSize = 13.5.sp,
                        fontFamily = fontFamily,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(22.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = muted,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        // Instant inline search results card
        if (trimmed.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(surface.copy(alpha = 0.98f))
                    .border(1.dp, onBg.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (filtered.isEmpty()) {
                    Text(
                        text = "No installed apps match \"$trimmed\"",
                        color = muted,
                        fontSize = 12.sp,
                        fontFamily = fontFamily,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(primary.copy(alpha = 0.16f))
                            .border(1.dp, primary.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .clickable { onWebSearch(trimmed) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInBrowser,
                            contentDescription = "Search the web",
                            tint = primary,
                            modifier = Modifier.size(19.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Search the web for \"$trimmed\"",
                                color = onBg,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Opens in your default browser",
                                color = muted,
                                fontSize = 10.5.sp,
                                fontFamily = fontFamily,
                            )
                        }
                    }
                } else {
                    filtered.forEach { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onAppLaunch(app) }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AppIconTile(
                                app = app,
                                theme = theme,
                                showLabel = false,
                                iconSizeOverride = 34.dp,
                                onClick = { onAppLaunch(app) },
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.label,
                                    color = onBg,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = fontFamily,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = app.packageName,
                                    color = muted,
                                    fontSize = 10.5.sp,
                                    fontFamily = fontFamily,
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
