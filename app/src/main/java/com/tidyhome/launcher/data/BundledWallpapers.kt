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
        BundledWallpaper("wp_material_you", "Material Tonal", "Dynamic", R.drawable.wp_material_you),
        BundledWallpaper("wp_nothing_matrix", "Dot Matrix Red", "Minimal", R.drawable.wp_nothing_matrix),
        BundledWallpaper("wp_amoled_neon", "AMOLED Cyan Rim", "AMOLED", R.drawable.wp_amoled_neon),
        BundledWallpaper("wp_pastel_kawaii", "Pastel Clouds", "Cute", R.drawable.wp_pastel_kawaii),
        BundledWallpaper("wp_genre_medieval", "Parchment Realm", "Medieval", R.drawable.wp_genre_medieval),
        BundledWallpaper("wp_genre_apocalypse", "Rust & Hazard", "Apocalypse", R.drawable.wp_genre_apocalypse),
        BundledWallpaper("wp_genre_hacking", "Terminal Matrix", "Hacking", R.drawable.wp_genre_hacking),
        BundledWallpaper("wp_genre_anime", "Azure Sky", "Anime", R.drawable.wp_genre_anime),
        BundledWallpaper("wp_genre_myths", "Marble & Aegean", "Myths", R.drawable.wp_genre_myths),
        BundledWallpaper("wp_genre_horror", "Crimson Mist", "Horror", R.drawable.wp_genre_horror),
    )

    fun byId(id: String?): BundledWallpaper? =
        if (id.isNullOrBlank()) null else all.firstOrNull { it.id == id }
}
