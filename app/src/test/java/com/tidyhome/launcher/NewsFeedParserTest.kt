package com.tidyhome.launcher

import com.tidyhome.launcher.data.NewsFeedParser
import com.tidyhome.launcher.model.NewsFeedSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NewsFeedParserTest {

    private val source = NewsFeedSource(
        id = "test-rss",
        name = "Test Source",
        url = "https://example.com/feed.xml",
        category = "Tech",
        enabled = true,
    )

    @Test
    fun parseRss2_extractsCleanArticlesAndSkipsUnsafeLinks() {
        val rssXml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <rss version="2.0">
              <channel>
                <title>Test Channel</title>
                <item>
                  <title>Compose &amp; Kotlin 2.0 &lt;em&gt;News&lt;/em&gt;</title>
                  <link>https://example.com/post-1</link>
                  <description><![CDATA[<p>Hello <b>world</b> &amp; friends!</p>]]></description>
                  <pubDate>Sat, 26 Dec 2026 18:00:00 +0000</pubDate>
                </item>
                <item>
                  <title>Unsafe Link Item</title>
                  <link>javascript:alert(1)</link>
                  <description>Should be skipped</description>
                </item>
              </channel>
            </rss>
        """.trimIndent()

        val articles = NewsFeedParser.parse(rssXml, source)
        assertEquals(1, articles.size)
        val a = articles.first()
        assertEquals("Compose & Kotlin 2.0 News", a.title)
        assertEquals("https://example.com/post-1", a.link)
        assertEquals("Hello world & friends!", a.summary)
        assertEquals("Test Source", a.sourceName)
        assertEquals("Tech", a.category)
        assertTrue(a.publishedAtMs > 0L)
    }

    @Test
    fun parseAtom_extractsEntriesWithHrefLinks() {
        val atomXml = """
            <?xml version="1.0" encoding="utf-8"?>
            <feed xmlns="http://www.w3.org/2005/Atom">
              <title>Atom Feed</title>
              <entry>
                <title>Atom Story One</title>
                <link rel="alternate" href="https://example.com/atom-1" />
                <summary>Short &quot;summary&quot; text.</summary>
                <updated>2026-12-26T17:30:00Z</updated>
              </entry>
            </feed>
        """.trimIndent()

        val articles = NewsFeedParser.parse(atomXml, source)
        assertEquals(1, articles.size)
        val a = articles.first()
        assertEquals("Atom Story One", a.title)
        assertEquals("https://example.com/atom-1", a.link)
        assertEquals("Short \"summary\" text.", a.summary)
        assertTrue(a.publishedAtMs > 0L)
    }

    @Test
    fun relativeTimeLabel_formatsMinutesHoursDays() {
        val now = 10_000_000_000L
        assertEquals("Just now", NewsFeedParser.relativeTimeLabel(now - 20_000L, now))
        assertEquals("15m ago", NewsFeedParser.relativeTimeLabel(now - 15 * 60_000L, now))
        assertEquals("3h ago", NewsFeedParser.relativeTimeLabel(now - 3 * 3_600_000L, now))
        assertEquals("2d ago", NewsFeedParser.relativeTimeLabel(now - 2 * 24 * 3_600_000L, now))
    }
}
