package com.tidyhome.launcher

import com.tidyhome.launcher.data.CustomIconParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CustomIconTest {

    @Test
    fun supportedImageExtensions_matchesPopularRasterFormats() {
        assertTrue(CustomIconParser.isSupportedImageName("calendar.png"))
        assertTrue(CustomIconParser.isSupportedImageName("icons/maps.WEBP"))
        assertTrue(CustomIconParser.isSupportedImageName("notes.jpg"))
        assertTrue(CustomIconParser.isSupportedImageName("camera.jpeg"))
        assertTrue(CustomIconParser.isSupportedImageName("badge.gif"))
        assertTrue(CustomIconParser.isSupportedImageName("retro.bmp"))
        assertFalse(CustomIconParser.isSupportedImageName("appfilter.xml"))
        assertFalse(CustomIconParser.isSupportedImageName("README.md"))
    }

    @Test
    fun safeZipEntryName_blocksPathTraversal() {
        assertTrue(CustomIconParser.isSafeZipEntryName("icons/calendar.png"))
        assertTrue(CustomIconParser.isSafeZipEntryName("spotify.webp"))
        assertFalse(CustomIconParser.isSafeZipEntryName("../escape.png"))
        assertFalse(CustomIconParser.isSafeZipEntryName("icons/../../etc/passwd"))
        assertFalse(CustomIconParser.isSafeZipEntryName("/absolute/path.png"))
    }

    @Test
    fun normalizeMatchName_stripsPathExtensionPunctuationAndCase() {
        assertEquals("googlemaps", CustomIconParser.normalizeMatchName("icons/Google_Maps.png"))
        assertEquals("spotify", CustomIconParser.normalizeMatchName("com.spotify.music/Spotify.webp".substringAfterLast('/')))
    }

    @Test
    fun parseAppFilterXml_extractsComponentMappings() {
        val xml = """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
                <item component="ComponentInfo{com.google.android.gm/com.google.android.gm.ConversationListActivityGmail}" drawable="ic_gmail" />
                <item component="ComponentInfo{com.spotify.music/com.spotify.music.MainActivity}" drawable="ic_spotify" />
                <item component="invalid" drawable="ignored" />
            </resources>
        """.trimIndent()
        val map = CustomIconParser.parseAppFilterXml(xml)
        assertEquals(2, map.size)
        assertEquals("ic_gmail", map["com.google.android.gm/com.google.android.gm.ConversationListActivityGmail"])
        assertEquals("ic_spotify", map["com.spotify.music/com.spotify.music.MainActivity"])
    }
}
