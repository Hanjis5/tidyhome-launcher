package com.tidyhome.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RssFeed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tidyhome.launcher.data.NewsFeedParser
import com.tidyhome.launcher.data.NewsFeedRepository
import com.tidyhome.launcher.model.LauncherTheme
import com.tidyhome.launcher.model.NewsArticle
import com.tidyhome.launcher.model.NewsFeedConfig
import com.tidyhome.launcher.model.NewsFeedSource
import com.tidyhome.launcher.ui.theme.toComposeColor
import com.tidyhome.launcher.ui.theme.toComposeFontFamily

@Composable
fun NewsFeedPanel(
    theme: LauncherTheme,
    config: NewsFeedConfig,
    articles: List<NewsArticle>,
    isLoading: Boolean,
    statusMessage: String? = null,
    onRefresh: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onArticleClick: (NewsArticle) -> Unit,
    onManageFeeds: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val surface = theme.colors.surfaceHex.toComposeColor()
    val onBg = theme.colors.onBackgroundHex.toComposeColor()
    val muted = theme.colors.onSurfaceMutedHex.toComposeColor()
    val primary = theme.colors.primaryHex.toComposeColor()
    val fontFamily = theme.typography.fontFamily.toComposeFontFamily()

    val enabledCategories = remember(config.sources) {
        listOf("All") + config.sources
            .filter { it.enabled }
            .map { it.category }
            .distinct()
    }
    val activeCategory = if (config.selectedCategory in enabledCategories) config.selectedCategory else "All"
    val visibleArticles = remember(articles, activeCategory) {
        if (activeCategory == "All") articles
        else articles.filter { it.category.equals(activeCategory, ignoreCase = true) }
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(surface.copy(alpha = 0.86f))
            .border(1.dp, onBg.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
            .padding(14.dp),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(primary.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RssFeed,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column {
                    Text(
                        text = "News Feed",
                        color = onBg,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamily,
                    )
                    Text(
                        text = "${config.sources.count { it.enabled }} active feed(s) · no ads or tracking",
                        color = muted,
                        fontSize = 10.5.sp,
                        fontFamily = fontFamily,
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(onBg.copy(alpha = 0.08f))
                        .clickable(enabled = !isLoading) { onRefresh() },
                    contentAlignment = Alignment.Center,
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = primary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(15.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh news",
                            tint = onBg,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(primary.copy(alpha = 0.18f))
                        .border(1.dp, primary.copy(alpha = 0.45f), CircleShape)
                        .clickable { onManageFeeds() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Customize feeds",
                        tint = primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Category filter chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(enabledCategories) { cat ->
                val selected = cat == activeCategory
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) primary else onBg.copy(alpha = 0.07f))
                        .border(
                            width = 1.dp,
                            color = if (selected) primary else onBg.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(14.dp),
                        )
                        .clickable { onSelectCategory(cat) }
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = cat,
                        color = if (selected) {
                            if (theme.isDark) Color(0xFF0A0F1D) else Color.White
                        } else onBg,
                        fontSize = 11.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        fontFamily = fontFamily,
                    )
                }
            }
        }

        if (!statusMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = statusMessage,
                color = muted,
                fontSize = 10.5.sp,
                fontFamily = fontFamily,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Article list
        if (visibleArticles.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Rounded.RssFeed,
                    contentDescription = null,
                    tint = primary.copy(alpha = 0.7f),
                    modifier = Modifier.size(34.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isLoading) "Loading your feeds…" else "No articles yet",
                    color = onBg,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fontFamily,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (config.sources.none { it.enabled }) {
                        "Enable a preset source or add your own RSS link."
                    } else {
                        "Tap Refresh to fetch latest stories from your enabled feeds."
                    },
                    color = muted,
                    fontSize = 12.sp,
                    fontFamily = fontFamily,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onRefresh) {
                        Text("Refresh", color = primary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(onClick = onManageFeeds) {
                        Text("Customize", color = onBg, fontSize = 12.sp)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(visibleArticles, key = { it.id }) { article ->
                    ArticleCard(
                        article = article,
                        theme = theme,
                        showSummary = config.showSummaries,
                        onClick = { onArticleClick(article) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ArticleCard(
    article: NewsArticle,
    theme: LauncherTheme,
    showSummary: Boolean,
    onClick: () -> Unit,
) {
    val onBg = theme.colors.onBackgroundHex.toComposeColor()
    val muted = theme.colors.onSurfaceMutedHex.toComposeColor()
    val primary = theme.colors.primaryHex.toComposeColor()
    val fontFamily = theme.typography.fontFamily.toComposeFontFamily()
    val timeLabel = remember(article.publishedAtMs) {
        NewsFeedParser.relativeTimeLabel(article.publishedAtMs)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(onBg.copy(alpha = 0.055f))
            .border(1.dp, onBg.copy(alpha = 0.09f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = article.sourceName,
                    color = primary,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                )
                if (timeLabel.isNotBlank()) {
                    Text(
                        text = "· $timeLabel",
                        color = muted,
                        fontSize = 10.5.sp,
                        fontFamily = fontFamily,
                    )
                }
            }
            Icon(
                imageVector = Icons.Rounded.OpenInNew,
                contentDescription = "Open article",
                tint = muted.copy(alpha = 0.7f),
                modifier = Modifier.size(13.dp),
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = article.title,
            color = onBg,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = fontFamily,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (showSummary && article.summary.isNotBlank()) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = article.summary,
                color = muted,
                fontSize = 11.5.sp,
                fontFamily = fontFamily,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun NewsFeedSettingsDialog(
    theme: LauncherTheme,
    config: NewsFeedConfig,
    onUpdateConfig: (NewsFeedConfig) -> Unit,
    onDismiss: () -> Unit,
) {
    val surface = theme.colors.surfaceHex.toComposeColor()
    val onBg = theme.colors.onBackgroundHex.toComposeColor()
    val muted = theme.colors.onSurfaceMutedHex.toComposeColor()
    val primary = theme.colors.primaryHex.toComposeColor()

    var newName by remember { mutableStateOf("") }
    var newUrl by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("Custom") }
    var urlError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = surface,
        title = {
            Text("Customize News Feed", color = onBg, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Show article summaries", color = onBg, fontSize = 13.sp)
                    Switch(
                        checked = config.showSummaries,
                        onCheckedChange = { onUpdateConfig(config.copy(showSummaries = it)) },
                    )
                }

                Text("Sources (RSS / Atom)", color = muted, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                config.sources.forEach { source ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(onBg.copy(alpha = 0.05f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = source.name,
                                color = onBg,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = source.category,
                                color = muted,
                                fontSize = 10.5.sp,
                            )
                        }
                        Switch(
                            checked = source.enabled,
                            onCheckedChange = { checked ->
                                val updated = config.sources.map {
                                    if (it.id == source.id) it.copy(enabled = checked) else it
                                }
                                onUpdateConfig(config.copy(sources = updated))
                            },
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable {
                                    onUpdateConfig(config.copy(sources = config.sources.filterNot { it.id == source.id }))
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Remove ${source.name}",
                                tint = muted,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text("Add custom RSS / Atom feed", color = muted, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Name (e.g. Ars Technica)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = newUrl,
                    onValueChange = {
                        newUrl = it
                        urlError = null
                    },
                    label = { Text("Feed URL (https://…)") },
                    singleLine = true,
                    isError = urlError != null,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = newCategory,
                    onValueChange = { newCategory = it },
                    label = { Text("Category") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (urlError != null) {
                    Text(urlError!!, color = Color(0xFFEF4444), fontSize = 11.sp)
                }
                OutlinedButton(
                    onClick = {
                        val trimmedUrl = newUrl.trim()
                        val trimmedName = newName.trim().ifBlank { trimmedUrl.removePrefix("https://").removePrefix("http://").substringBefore("/") }
                        if (!NewsFeedRepository.isSafeHttpUrl(trimmedUrl)) {
                            urlError = "Enter a valid https:// or http:// RSS URL"
                        } else {
                            val newSource = NewsFeedSource(
                                id = "custom-${System.currentTimeMillis()}",
                                name = trimmedName,
                                url = trimmedUrl,
                                category = newCategory.trim().ifBlank { "Custom" },
                                enabled = true,
                            )
                            onUpdateConfig(config.copy(sources = config.sources + newSource))
                            newName = ""
                            newUrl = ""
                            newCategory = "Custom"
                            urlError = null
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add feed", color = primary, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = primary, fontWeight = FontWeight.Bold)
            }
        },
    )
}
