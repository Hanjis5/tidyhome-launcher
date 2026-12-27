package com.tidyhome.launcher.domain

import com.tidyhome.launcher.model.AppInfo
import java.util.Locale

/**
 * Pure on-device app categorizer.
 * Uses known package hints and label keywords only — zero network lookups.
 * Unrecognized apps return null so they stay ungrouped (never forced into a wrong folder).
 */
object AppCategorizer {

    const val GAMES = "Games"
    const val SOCIAL = "Social"
    const val MEDIA = "Media"
    const val MONEY = "Money"
    const val SHOPPING = "Shopping"
    const val TOOLS = "Tools"
    const val PRODUCTIVITY = "Productivity"
    const val TRAVEL = "Travel"

    private val exactPackageHints: Map<String, String> = mapOf(
        "com.spotify.music" to MEDIA,
        "com.google.android.youtube" to MEDIA,
        "com.netflix.mediaclient" to MEDIA,
        "com.google.android.apps.youtube.music" to MEDIA,
        "com.google.android.apps.photos" to MEDIA,
        "com.google.android.GoogleCamera" to MEDIA,
        "com.android.camera" to MEDIA,
        "com.instagram.android" to SOCIAL,
        "com.whatsapp" to SOCIAL,
        "com.discord" to SOCIAL,
        "com.reddit.frontpage" to SOCIAL,
        "org.telegram.messenger" to SOCIAL,
        "com.snapchat.android" to SOCIAL,
        "com.twitter.android" to SOCIAL,
        "com.facebook.katana" to SOCIAL,
        "com.slack" to SOCIAL,
        "com.google.android.apps.messaging" to SOCIAL,
        "com.google.android.gm" to PRODUCTIVITY,
        "com.google.android.calendar" to PRODUCTIVITY,
        "com.google.android.apps.docs" to PRODUCTIVITY,
        "com.google.android.keep" to PRODUCTIVITY,
        "com.microsoft.office.outlook" to PRODUCTIVITY,
        "com.notion.id" to PRODUCTIVITY,
        "com.google.android.calculator" to TOOLS,
        "com.google.android.deskclock" to TOOLS,
        "com.android.settings" to TOOLS,
        "com.google.android.apps.nbu.files" to TOOLS,
        "com.google.android.apps.weather" to TOOLS,
        "com.google.android.apps.maps" to TRAVEL,
        "com.waze" to TRAVEL,
        "com.ubercab" to TRAVEL,
        "com.lyft.android" to TRAVEL,
        "com.airbnb.android" to TRAVEL,
        "com.amazon.mShop.android.shopping" to SHOPPING,
        "com.ebay.mobile" to SHOPPING,
        "com.target.ui" to SHOPPING,
        "com.etsy.android" to SHOPPING,
        "com.paypal.android.p2pmobile" to MONEY,
        "com.venmo" to MONEY,
        "com.squareup.cash" to MONEY,
        "com.robinhood.android" to MONEY,
        "com.chase.sig.android" to MONEY,
        "com.coinbase.android" to MONEY,
    )

    private val keywordRules: List<Pair<String, List<String>>> = listOf(
        GAMES to listOf("game", "chess", "puzzle", "minecraft", "roblox", "pokemon", "arcade", "clash", "solitaire"),
        MONEY to listOf("bank", "wallet", "pay", "finance", "credit", "invest", "budget", "venmo", "cashapp", "money", "crypto"),
        SHOPPING to listOf("shop", "store", "market", "amazon", "deal", "cart", "ebay", "walmart", "target"),
        TRAVEL to listOf("maps", "uber", "lyft", "flight", "hotel", "transit", "airline", "airbnb", "waze", "gps", "navigation"),
        SOCIAL to listOf("chat", "messenger", "social", "discord", "reddit", "telegram", "whatsapp", "instagram", "slack", "signal", "mastodon"),
        MEDIA to listOf("music", "video", "stream", "podcast", "spotify", "youtube", "netflix", "twitch", "camera", "gallery", "photo", "radio", "plex"),
        PRODUCTIVITY to listOf("mail", "calendar", "notes", "docs", "sheet", "todo", "tasks", "drive", "notion", "outlook", "office", "pdf", "keep"),
        TOOLS to listOf("calc", "clock", "timer", "settings", "files", "weather", "compass", "scanner", "flashlight", "terminal", "authenticator", "backup", "vpn"),
    )

    /**
     * Categorizes an app using on-device signals only.
     * Pass [androidCategory] if queried from `ApplicationInfo.category` (API 26+).
     * Returns null when uncertain so uncategorized apps stay ungrouped.
     */
    fun categorize(app: AppInfo, androidCategory: Int? = null): String? {
        // 1. Exact package match
        exactPackageHints[app.packageName]?.let { return it }

        // 2. Android ApplicationInfo.category constants (values hardcoded so this stays Android-free for JVM tests)
        when (androidCategory) {
            0 -> return GAMES // CATEGORY_GAME
            1, 2, 3 -> return MEDIA // AUDIO, VIDEO, IMAGE
            4 -> return SOCIAL // CATEGORY_SOCIAL
            6 -> return TRAVEL // CATEGORY_MAPS
            7 -> return PRODUCTIVITY // CATEGORY_PRODUCTIVITY
        }

        // 3. Conservative keyword match on label / package name
        val haystack = "${app.label} ${app.packageName}".lowercase(Locale.US)
        for ((category, keywords) in keywordRules) {
            if (keywords.any { haystack.contains(it) }) {
                return category
            }
        }

        // Uncertain: leave ungrouped
        return null
    }
}
