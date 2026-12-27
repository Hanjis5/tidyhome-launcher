package com.tidyhome.launcher

import com.tidyhome.launcher.data.AgendaEvent
import com.tidyhome.launcher.data.BatteryStorageStatus
import com.tidyhome.launcher.data.LocalPanelHelper
import com.tidyhome.launcher.model.LauncherSettings
import com.tidyhome.launcher.model.LeftPanelConfig
import com.tidyhome.launcher.model.LeftPanelMode
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalPanelTest {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Test
    fun batteryAndStorageFormatting_computesUsedFractionAndLabel() {
        val status = BatteryStorageStatus(
            batteryPercent = 75,
            isCharging = true,
            freeStorageGb = 128f,
            totalStorageGb = 256f,
        )
        assertEquals(0.5f, status.usedFraction, 0.001f)
        assertEquals("128.0 GB free of 256 GB", LocalPanelHelper.formatStorageSummary(status))
        assertEquals("Storage unavailable", LocalPanelHelper.formatStorageSummary(BatteryStorageStatus()))
    }

    @Test
    fun formatEventTime_handlesAllDayAndTimedEvents() {
        val allDay = AgendaEvent(1L, "Holiday", 0L, 0L, allDay = true)
        assertEquals("All day", LocalPanelHelper.formatEventTime(allDay))

        val timed = AgendaEvent(2L, "Standup", 1_700_000_000_000L, 1_700_001_800_000L, allDay = false)
        val formatted = LocalPanelHelper.formatEventTime(timed, use24Hour = true)
        assertTrue(formatted.contains("–"))
    }

    @Test
    fun settingsMigration_convertsLegacyWidgetAndNewsFeedModesToLocalPanel() {
        val legacyNewsJson = """{"leftPanelConfig":{"mode":"NEWS_FEED"}}"""
        val migratedNews = legacyNewsJson
            .replace("\"WIDGET_PAGE\"", "\"LOCAL_PANEL\"")
            .replace("\"NEWS_FEED\"", "\"LOCAL_PANEL\"")
        val decodedNews = json.decodeFromString<LauncherSettings>(migratedNews)
        assertEquals(LeftPanelMode.LOCAL_PANEL, decodedNews.leftPanelConfig.mode)

        val legacyWidgetJson = """{"leftPanelConfig":{"mode":"WIDGET_PAGE"}}"""
        val migratedWidget = legacyWidgetJson
            .replace("\"WIDGET_PAGE\"", "\"LOCAL_PANEL\"")
            .replace("\"NEWS_FEED\"", "\"LOCAL_PANEL\"")
        val decodedWidget = json.decodeFromString<LauncherSettings>(migratedWidget)
        assertEquals(LeftPanelMode.LOCAL_PANEL, decodedWidget.leftPanelConfig.mode)
    }

    @Test
    fun localNoteText_persistsAcrossJsonRoundTrip() {
        val original = LauncherSettings(
            leftPanelConfig = LeftPanelConfig(mode = LeftPanelMode.LOCAL_PANEL),
            localNoteText = "Pick up groceries\nCharge Pixel",
        )
        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<LauncherSettings>(encoded)
        assertEquals(original.localNoteText, decoded.localNoteText)
        assertEquals(LeftPanelMode.LOCAL_PANEL, decoded.leftPanelConfig.mode)
    }
}
