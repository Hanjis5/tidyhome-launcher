package com.tidyhome.launcher

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.tidyhome.launcher.data.BundledThemes
import com.tidyhome.launcher.domain.LayoutOrganizer
import com.tidyhome.launcher.model.AppInfo
import com.tidyhome.launcher.ui.screens.ThemeGalleryScreen
import com.tidyhome.launcher.ui.theme.TidyHomeTheme
import org.junit.Rule
import org.junit.Test

/**
 * Renders the FULL 19-theme gallery in a single tall viewport so every bundled theme
 * card is visible simultaneously without cropping.
 */
class FullGalleryScreenshotTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_6.copy(screenHeight = 6200),
        theme = "android:Theme.Material.NoActionBar",
        showSystemUi = false,
    )

    private val sampleApps = listOf(
        AppInfo("com.google.android.apps.maps", "Main", "Maps", accentColorArgb = 0xFF10B981.toInt()),
        AppInfo("com.spotify.music", "Main", "Spotify", accentColorArgb = 0xFF22C55E.toInt()),
        AppInfo("com.google.android.calendar", "Main", "Calendar", accentColorArgb = 0xFF3B82F6.toInt()),
        AppInfo("com.google.android.calculator", "Main", "Calculator", accentColorArgb = 0xFF6366F1.toInt()),
    )

    @Test
    fun full_theme_gallery_all_19() {
        val active = BundledThemes.croissantRover
        paparazzi.snapshot {
            TidyHomeTheme(active) {
                ThemeGalleryScreen(
                    activeTheme = active,
                    allThemes = BundledThemes.all,
                    bundledIds = BundledThemes.all.map { it.id }.toSet(),
                    sampleApps = LayoutOrganizer.sortAppsAlphabetically(sampleApps),
                    onApplyTheme = {},
                    onExportTheme = {},
                    onImportThemeClick = {},
                    onDeleteCustomTheme = {},
                    onDismiss = {},
                )
            }
        }
    }
}
