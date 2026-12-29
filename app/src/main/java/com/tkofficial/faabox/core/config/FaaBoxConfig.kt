package com.tkofficial.faabox.core.config

object FaaBoxConfig {
    const val APP_NAME = "FaaBox"
    const val DEVELOPER_CREDIT = "Mr TK"
    const val BASE_URL = "https://mrtkmovieapi.tk-anis18.workers.dev/"
    const val HEALTH_ENDPOINT = "api/health"
    const val NETWORK_TIMEOUT_SECONDS = 15L
    const val HEALTH_TIMEOUT_SECONDS = 5L
    const val HOME_CACHE_KEY = "home_feed_v1"
    const val TRENDING_CACHE_KEY = "trending_feed_v1"
    const val SEARCH_DEBOUNCE_MS = 380L
    const val HERO_AUTO_ROTATE_MS = 6500L
    const val PART2_PLAYBACK_ENABLED = true
    const val PART2_DOWNLOADS_ENABLED = true
    const val DEFAULT_DISPLAY_NAME = "Viewer"

    fun verifiedMediaUrl(id: String, season: Int = 0, episode: Int = 0): String =
        "${BASE_URL}api/media/${java.net.URLEncoder.encode(id, "UTF-8")}?season=$season&episode=$episode"

    // Supported browse filters verified against live /api/browse
    val VERIFIED_GENRES = listOf(
        "Action", "Adventure", "Animation", "Anime", "Comedy", "Crime",
        "Documentary", "Drama", "Family", "Fantasy", "Horror", "Mystery",
        "Romance", "Sci-Fi", "Thriller"
    )

    val VERIFIED_COUNTRIES = listOf(
        "United States", "United Kingdom", "Korea", "Japan", "India",
        "Bangladesh", "France", "Spain", "Germany", "Canada", "China", "Nigeria"
    )

    val VERIFIED_YEARS = listOf(
        "2026", "2025", "2024", "2023", "2022", "2021", "2020", "2019", "2018", "2015", "2010"
    )

    val VERIFIED_SORTS = listOf(
        "popular" to "Popular",
        "latest" to "Latest",
        "rating" to "Rating"
    )

    val CUSTOM_ACCENT_SWATCHES = listOf(
        0xFF20D6A0L, // Emerald
        0xFF399BFFL, // Ocean Blue
        0xFFF06AAEL, // Royal Pink
        0xFF9A78FFL, // Violet Aura
        0xFFFF7A59L, // Sunset Coral
        0xFFFFC857L, // Cinema Gold
        0xFF38BDF8L, // Sky Cyan
        0xFFE2E8F0L  // Silver Frost
    )
}
