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
        // Scenic & Genre 20-Pack (WebP, 1080x2000)
        BundledWallpaper("wp_pack_ancient_egypt", "Ancient Egypt", "History", R.drawable.wp_pack_ancient_egypt),
        BundledWallpaper("wp_pack_greek_mythology", "Greek Mythology", "Myths", R.drawable.wp_pack_greek_mythology),
        BundledWallpaper("wp_pack_norse_mythology", "Norse Mythology", "Myths", R.drawable.wp_pack_norse_mythology),
        BundledWallpaper("wp_pack_japanese_folklore", "Japanese Folklore", "Myths", R.drawable.wp_pack_japanese_folklore),
        BundledWallpaper("wp_pack_atlantis", "Atlantis", "Myths", R.drawable.wp_pack_atlantis),
        BundledWallpaper("wp_pack_medieval_castle", "Medieval Castle", "Medieval", R.drawable.wp_pack_medieval_castle),
        BundledWallpaper("wp_pack_age_of_exploration", "Age of Exploration", "History", R.drawable.wp_pack_age_of_exploration),
        BundledWallpaper("wp_pack_noir_mystery", "Noir Mystery", "Mystery", R.drawable.wp_pack_noir_mystery),
        BundledWallpaper("wp_pack_magical_library", "Magical Library", "Fantasy", R.drawable.wp_pack_magical_library),
        BundledWallpaper("wp_pack_cosmic_mystery", "Cosmic Mystery", "Space", R.drawable.wp_pack_cosmic_mystery),
        BundledWallpaper("wp_pack_deep_sea_mystery", "Deep Sea Mystery", "Nature", R.drawable.wp_pack_deep_sea_mystery),
        BundledWallpaper("wp_pack_cyberpunk_city", "Cyberpunk City", "Sci-Fi", R.drawable.wp_pack_cyberpunk_city),
        BundledWallpaper("wp_pack_space_exploration", "Space Exploration", "Space", R.drawable.wp_pack_space_exploration),
        BundledWallpaper("wp_pack_alien_world", "Alien World", "Sci-Fi", R.drawable.wp_pack_alien_world),
        BundledWallpaper("wp_pack_quantum_science", "Quantum Science", "Science", R.drawable.wp_pack_quantum_science),
        BundledWallpaper("wp_pack_microscopic_world", "Microscopic World", "Science", R.drawable.wp_pack_microscopic_world),
        BundledWallpaper("wp_pack_astronomy", "Astronomy", "Space", R.drawable.wp_pack_astronomy),
        BundledWallpaper("wp_pack_renaissance_art", "Renaissance Art", "Art", R.drawable.wp_pack_renaissance_art),
        BundledWallpaper("wp_pack_surrealism_dreamscape", "Surrealism Dreamscape", "Art", R.drawable.wp_pack_surrealism_dreamscape),
        BundledWallpaper("wp_pack_abstract_art", "Abstract Art", "Art", R.drawable.wp_pack_abstract_art),
    )

    fun byId(id: String?): BundledWallpaper? =
        if (id.isNullOrBlank()) null else all.firstOrNull { it.id == id }
}
