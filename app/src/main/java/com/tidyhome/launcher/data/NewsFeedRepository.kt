package com.tidyhome.launcher.data

import android.content.Context
import com.tidyhome.launcher.model.NewsArticle
import com.tidyhome.launcher.model.NewsFeedSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.File
import java.io.InputStream
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class NewsFetchResult(
    val articles: List<NewsArticle>,
    val updatedAtEpochMs: Long,
    val failedSources: List<String> = emptyList(),
)

/**
 * Lightweight, privacy-first RSS 2.0 / Atom fetcher and parser.
 * Connects strictly to URLs explicitly enabled by the user — zero analytics, zero ads, zero third-party SDKs.
 */
class NewsFeedRepository(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val cacheFile: File
        get() = File(context.filesDir, "tidyhome_state/news_cache.json").apply {
            parentFile?.mkdirs()
        }

    suspend fun loadCachedArticles(): List<NewsArticle> = withContext(Dispatchers.IO) {
        val file = cacheFile
        if (!file.exists()) return@withContext emptyList()
        runCatching {
            json.decodeFromString<List<NewsArticle>>(file.readText())
        }.getOrDefault(emptyList())
    }

    suspend fun fetchFeeds(
        sources: List<NewsFeedSource>,
        maxItems: Int = 30,
    ): NewsFetchResult = withContext(Dispatchers.IO) {
        val enabled = sources.filter { it.enabled && isSafeHttpUrl(it.url) }
        if (enabled.isEmpty()) {
            return@withContext NewsFetchResult(emptyList(), System.currentTimeMillis(), emptyList())
        }

        val failed = mutableListOf<String>()
        val allArticles = coroutineScope {
            enabled.map { source ->
                async {
                    runCatching {
                        val xml = downloadFeed(source.url)
                        NewsFeedParser.parse(xml, source)
                    }.getOrElse {
                        synchronized(failed) { failed.add(source.name) }
                        emptyList()
                    }
                }
            }.awaitAll().flatten()
        }

        val deduped = allArticles
            .distinctBy { it.link.ifBlank { it.title } }
            .sortedByDescending { it.publishedAtMs }
            .take(maxItems.coerceIn(5, 100))

        if (deduped.isNotEmpty()) {
            runCatching {
                cacheFile.writeText(json.encodeToString(deduped))
            }
        }

        NewsFetchResult(
            articles = deduped,
            updatedAtEpochMs = System.currentTimeMillis(),
            failedSources = failed,
        )
    }

    private fun downloadFeed(rawUrl: String): String {
        val url = URL(rawUrl.trim())
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8_000
            readTimeout = 8_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "TidyHomeLauncher/0.6 RSS-Reader")
            setRequestProperty("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml")
        }
        return try {
            val code = conn.responseCode
            if (code !in 200..299) error("HTTP $code")
            conn.inputStream.use { readBoundedUtf8(it, MAX_FEED_BYTES) }
        } finally {
            conn.disconnect()
        }
    }

    private fun readBoundedUtf8(stream: InputStream, maxBytes: Int): String {
        val buffer = ByteArray(8192)
        val out = java.io.ByteArrayOutputStream()
        var total = 0
        while (total < maxBytes) {
            val read = stream.read(buffer, 0, minOf(buffer.size, maxBytes - total))
            if (read <= 0) break
            out.write(buffer, 0, read)
            total += read
        }
        return out.toString(Charsets.UTF_8.name())
    }

    companion object {
        private const val MAX_FEED_BYTES = 2 * 1024 * 1024 // 2 MB cap per feed

        fun isSafeHttpUrl(url: String): Boolean {
            val trimmed = url.trim().lowercase(Locale.ROOT)
            return trimmed.startsWith("https://") || trimmed.startsWith("http://")
        }
    }
}

/**
 * Pure JVM-testable RSS 2.0 and Atom XML parser using XmlPullParser.
 */
object NewsFeedParser {
    private val rfc822Formats = listOf(
        "EEE, dd MMM yyyy HH:mm:ss Z",
        "EEE, dd MMM yyyy HH:mm:ss zzz",
        "dd MMM yyyy HH:mm:ss Z",
        "EEE, d MMM yyyy HH:mm:ss Z",
        "yyyy-MM-dd HH:mm:ss",
    )

    fun parse(xml: String, source: NewsFeedSource): List<NewsArticle> {
        if (xml.isBlank()) return emptyList()
        val factory = XmlPullParserFactory.newInstance().apply { isNamespaceAware = false }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml.trimStart('\uFEFF')))

        val articles = mutableListOf<NewsArticle>()
        var inEntry = false
        var isAtom = false
        var currentTag = ""
        var title = ""
        var link = ""
        var summary = ""
        var dateText = ""

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name?.lowercase(Locale.ROOT).orEmpty()
                    if (tag == "item" || tag == "entry") {
                        inEntry = true
                        isAtom = tag == "entry"
                        title = ""
                        link = ""
                        summary = ""
                        dateText = ""
                        currentTag = ""
                    } else if (inEntry) {
                        currentTag = tag
                        if (tag == "link") {
                            val href = parser.getAttributeValue(null, "href")
                            val rel = parser.getAttributeValue(null, "rel")
                            if (!href.isNullOrBlank() && (rel.isNullOrBlank() || rel == "alternate")) {
                                link = href.trim()
                            }
                        }
                    }
                }
                XmlPullParser.TEXT -> {
                    if (inEntry && currentTag.isNotBlank()) {
                        val text = parser.text.orEmpty()
                        when (currentTag) {
                            "title" -> title += text
                            "link" -> if (!isAtom || link.isBlank()) link += text
                            "description", "summary", "content", "content:encoded" -> {
                                if (summary.length < 1500) summary += text
                            }
                            "pubdate", "published", "updated", "dc:date" -> {
                                if (dateText.isBlank()) dateText = text
                            }
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val tag = parser.name?.lowercase(Locale.ROOT).orEmpty()
                    if ((tag == "item" || tag == "entry") && inEntry) {
                        val cleanTitle = cleanText(title)
                        val cleanLink = link.trim()
                        val cleanSummary = cleanText(summary).take(220)
                        if (cleanTitle.isNotBlank() && NewsFeedRepository.isSafeHttpUrl(cleanLink)) {
                            articles.add(
                                NewsArticle(
                                    id = "${source.id}-${cleanLink.hashCode()}",
                                    title = cleanTitle,
                                    link = cleanLink,
                                    sourceName = source.name,
                                    category = source.category,
                                    summary = cleanSummary,
                                    publishedAtMs = parseDateMs(dateText.trim()),
                                ),
                            )
                        }
                        inEntry = false
                        currentTag = ""
                    } else if (inEntry && tag == currentTag) {
                        currentTag = ""
                    }
                }
            }
            eventType = parser.next()
        }
        return articles
    }

    fun cleanText(raw: String): String {
        val noTags = raw.replace(Regex("<[^>]*>"), " ")
        return noTags
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&nbsp;", " ")
            .replace(Regex("&#(\\d+);")) { m ->
                m.groupValues[1].toIntOrNull()?.toChar()?.toString() ?: ""
            }
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun parseDateMs(raw: String): Long {
        if (raw.isBlank()) return 0L
        runCatching { return OffsetDateTime.parse(raw, DateTimeFormatter.ISO_OFFSET_DATE_TIME).toInstant().toEpochMilli() }
        runCatching { return Instant.parse(raw).toEpochMilli() }
        for (pattern in rfc822Formats) {
            runCatching {
                val fmt = SimpleDateFormat(pattern, Locale.US)
                val parsed = fmt.parse(raw)
                if (parsed != null) return parsed.time
            }
        }
        return 0L
    }

    fun relativeTimeLabel(publishedAtMs: Long, nowMs: Long = System.currentTimeMillis()): String {
        if (publishedAtMs <= 0L) return ""
        val diffMin = ((nowMs - publishedAtMs) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMin < 1L -> "Just now"
            diffMin < 60L -> "${diffMin}m ago"
            diffMin < 24L * 60L -> "${diffMin / 60L}h ago"
            else -> "${diffMin / (24L * 60L)}d ago"
        }
    }
}
