package com.tidyhome.launcher.data

import androidx.annotation.DrawableRes
import com.tidyhome.launcher.R

data class BundledWallpaper(
    val id: String,
    val name: String,
    val category: String,
    @DrawableRes val drawableRes: Int,
)

/**
 * Original bundled wallpaper pack stored directly inside the APK (no downloads, zero network).
 * Every bundled theme has a matching background, plus 3 extras.
 */
object BundledWallpapers {

    val all: List<BundledWallpaper> = listOf(
        BundledWallpaper("wp_croissant_rover", "Croissant Rover Night", "Signature", R.drawable.wp_croissant_rover),
        BundledWallpaper("wp_obsidian_dark", "Obsidian Nebula", "Dark", R.drawable.wp_obsidian_dark),
        BundledWallpaper("wp_paper_light", "Paper Ivory", "Light", R.drawable.wp_paper_light),
        BundledWallpaper("wp_chroma_pop", "Chroma Aurora", "Colorful", R.drawable.wp_chroma_pop),
        BundledWallpaper("wp_zen_minimal", "Zen Rings", "Minimal", R.drawable.wp_zen_minimal),
        BundledWallpaper("wp_sunset_glow", "Sunset Ridges", "Warm", R.drawable.wp_sunset_glow),
        BundledWallpaper("wp_deep_forest", "Misty Forest", "Nature", R.drawable.wp_deep_forest),
        BundledWallpaper("wp_retro_pixel", "Retro Sun", "Retro", R.drawable.wp_retro_pixel),
        BundledWallpaper("wp_high_contrast", "Grid Black", "Accessibility", R.drawable.wp_high_contrast),
        BundledWallpaper("wp_extra_ocean", "Pacific Midnight", "Extra", R.drawable.wp_extra_ocean),
        BundledWallpaper("wp_extra_dune", "Desert Dunes", "Extra", R.drawable.wp_extra_dune),
        BundledWallpaper("wp_extra_aurora", "Arctic Aurora", "Extra", R.drawable.wp_extra_aurora),
    )

    fun byId(id: String?): BundledWallpaper? =
        if (id.isNullOrBlank()) null else all.firstOrNull { it.id == id }
}
