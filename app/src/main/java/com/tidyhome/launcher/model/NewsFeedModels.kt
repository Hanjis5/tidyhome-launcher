package com.tidyhome.launcher.model

import kotlinx.serialization.Serializable

/**
 * A single user-configurable RSS/Atom feed source.
 */
@Serializable
data class NewsFeedSource(
    val id: String,
    val name: String,
    val url: String,
    val category: String = "General",
    val enabled: Boolean = true,
)

/**
 * A parsed article item from an RSS 2.0 or Atom feed.
 */
@Serializable
data class NewsArticle(
    val id: String,
    val title: String,
    val link: String,
    val sourceName: String,
    val category: String,
    val summary: String = "",
    val publishedAtMs: Long = 0L,
)

/**
 * User-customizable configuration for the Left of Home RSS News Feed panel.
 */
@Serializable
data class NewsFeedConfig(
    val sources: List<NewsFeedSource> = DefaultNewsFeeds.presets,
    val maxItems: Int = 30,
    val selectedCategory: String = "All",
    val showSummaries: Boolean = true,
)

object DefaultNewsFeeds {
    val presets: List<NewsFeedSource> = listOf(
        NewsFeedSource(
            id = "bbc-world",
            name = "BBC World",
            url = "https://feeds.bbci.co.uk/news/world/rss.xml",
            category = "World",
            enabled = true,
        ),
        NewsFeedSource(
            id = "npr-news",
            name = "NPR News",
            url = "https://feeds.npr.org/1001/rss.xml",
            category = "World",
            enabled = true,
        ),
        NewsFeedSource(
            id = "hacker-news",
            name = "Hacker News",
            url = "https://hnrss.org/frontpage",
            category = "Tech",
            enabled = true,
        ),
        NewsFeedSource(
            id = "nasa-news",
            name = "NASA",
            url = "https://www.nasa.gov/rss/dyn/breaking_news.rss",
            category = "Science",
            enabled = true,
        ),
        NewsFeedSource(
            id = "the-verge",
            name = "The Verge",
            url = "https://www.theverge.com/rss/index.xml",
            category = "Tech",
            enabled = false,
        ),
        NewsFeedSource(
            id = "ars-technica",
            name = "Ars Technica",
            url = "https://feeds.arstechnica.com/arstechnica/index",
            category = "Tech",
            enabled = false,
        ),
        NewsFeedSource(
            id = "science-daily",
            name = "ScienceDaily",
            url = "https://www.sciencedaily.com/rss/all.xml",
            category = "Science",
            enabled = false,
        ),
        NewsFeedSource(
            id = "ign-all",
            name = "IGN",
            url = "https://feeds.ign.com/ign/all",
            category = "Gaming",
            enabled = false,
        ),
        NewsFeedSource(
            id = "espn-top",
            name = "ESPN",
            url = "https://www.espn.com/espn/rss/news",
            category = "Sports",
            enabled = false,
        ),
    )

    val sampleArticles: List<NewsArticle> = listOf(
        NewsArticle(
            id = "s1",
            title = "Webb Telescope Captures New Details of Distant Exoplanet Atmosphere",
            link = "https://www.nasa.gov",
            sourceName = "NASA",
            category = "Science",
            summary = "Astronomers report fresh infrared spectra revealing layered clouds and trace water vapor in a nearby temperate world.",
            publishedAtMs = System.currentTimeMillis() - 42 * 60_000L,
        ),
        NewsArticle(
            id = "s2",
            title = "Open-Source Android Launchers Focus on Privacy and Zero Telemetry",
            link = "https://hnrss.org",
            sourceName = "Hacker News",
            category = "Tech",
            summary = "Developers share lightweight Kotlin and Jetpack Compose patterns for customizable home screens that fetch only user-picked RSS feeds.",
            publishedAtMs = System.currentTimeMillis() - 2 * 3_600_000L,
        ),
        NewsArticle(
            id = "s3",
            title = "Global Renewable Capacity Hits New Milestone Across Grid Storage",
            link = "https://feeds.bbci.co.uk",
            sourceName = "BBC World",
            category = "World",
            summary = "Battery installations doubled year over year as utilities prioritize fast-response clean energy balancing.",
            publishedAtMs = System.currentTimeMillis() - 5 * 3_600_000L,
        ),
        NewsArticle(
            id = "s4",
            title = "Weekend Briefing: Science, Cities, and What to Watch This Week",
            link = "https://feeds.npr.org",
            sourceName = "NPR News",
            category = "World",
            summary = "A concise roundup of top stories selected from your enabled feeds, with zero ads or tracking scripts.",
            publishedAtMs = System.currentTimeMillis() - 9 * 3_600_000L,
        ),
    )
}
