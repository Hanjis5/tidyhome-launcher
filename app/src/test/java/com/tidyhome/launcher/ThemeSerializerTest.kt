package com.tidyhome.launcher

import com.tidyhome.launcher.data.BundledThemes
import com.tidyhome.launcher.data.ThemeImportResult
import com.tidyhome.launcher.data.ThemeSerializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeSerializerTest {

    @Test
    fun allBundledThemes_areValidAndRoundTripCleanly() {
        assertTrue("Expected at least 19 bundled themes", BundledThemes.all.size >= 19)

        for (theme in BundledThemes.all) {
            val encoded = ThemeSerializer.encode(theme)
            val decoded = ThemeSerializer.decodeAndValidate(encoded)
            assertTrue("Theme ${theme.id} failed round-trip: $decoded", decoded is ThemeImportResult.Success)
            assertEquals(theme, (decoded as ThemeImportResult.Success).theme)
        }
    }

    @Test
    fun decodeAndValidate_rejectsInvalidHexColorAndEmptyJson() {
        val empty = ThemeSerializer.decodeAndValidate("   ")
        assertTrue(empty is ThemeImportResult.Failure)

        val badHex = ThemeSerializer.encode(BundledThemes.obsidianDark)
            .replace("#0A0F1D", "NOT_A_COLOR")
        val result = ThemeSerializer.decodeAndValidate(badHex)
        assertTrue(result is ThemeImportResult.Failure)
        assertTrue((result as ThemeImportResult.Failure).reason.contains("hex color", ignoreCase = true))
    }

    @Test
    fun suggestedFileName_usesTidyThemeExtension() {
        val name = ThemeSerializer.suggestedFileName(BundledThemes.chromaPop)
        assertEquals("chroma-pop.tidytheme.json", name)
    }
}
