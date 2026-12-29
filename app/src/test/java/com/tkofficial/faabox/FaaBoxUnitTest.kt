package com.tkofficial.faabox

import com.tkofficial.faabox.core.theme.ThemePreset
import com.tkofficial.faabox.core.theme.paletteForPreset
import com.tkofficial.faabox.data.remote.dto.HomeDataDto
import com.tkofficial.faabox.data.remote.dto.HomeSectionDto
import com.tkofficial.faabox.data.remote.dto.MediaItemDto
import com.tkofficial.faabox.data.remote.dto.TrendingCategoryDto
import com.tkofficial.faabox.data.remote.dto.TrendingDataDto
import com.tkofficial.faabox.data.remote.mapper.buildHomeFeed
import com.tkofficial.faabox.data.remote.mapper.toDomainOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FaaBoxUnitTest {

    @Test
    fun `mapper filters out promo other and empty id records`() {
        val promo = MediaItemDto(id = "0", type = "other", title = "MEGA SALE")
        val blankTitle = MediaItemDto(id = "12345", type = "movie", title = "  ")
        val valid = MediaItemDto(
            id = "6207982430134357800",
            type = "series",
            title = "Breaking Bad",
            releaseDate = "2008-01-20",
            imdbRating = 9.5,
            poster = "https://mrtkmovieapi.tk-anis18.workers.dev/api/image?u=test"
        )

        assertNull(promo.toDomainOrNull())
        assertNull(blankTitle.toDomainOrNull())
        val mapped = valid.toDomainOrNull()
        assertNotNull(mapped)
        assertEquals("2008", mapped?.year)
        assertEquals("9.5", mapped?.formattedRating)
        assertTrue(mapped?.isSeries == true)
    }

    @Test
    fun `buildHomeFeed sanitizes sections and extracts hero and genres`() {
        val items = (1..5).map { i ->
            MediaItemDto(
                id = "id_$i",
                type = "movie",
                title = "Title $i",
                genre = listOf("Action", "Drama"),
                imdbRating = 7.0 + i * 0.2,
                poster = "https://example.com/$i.jpg",
                hasResource = true
            )
        }
        val home = HomeDataDto(sections = listOf(HomeSectionDto(items = items + MediaItemDto(id = "0", type = "other", title = "AD"))))
        val trending = TrendingDataDto(
            hotSearches = listOf("Matrix", "Interstellar"),
            categories = listOf(TrendingCategoryDto(name = "Movie", items = items))
        )

        val feed = buildHomeFeed(home, trending, isFromCache = true)
        assertTrue(feed.isFromCache)
        assertEquals(2, feed.hotSearches.size)
        assertTrue(feed.heroItems.isNotEmpty())
        assertTrue(feed.availableGenres.contains("Action"))
        assertFalse(feed.heroItems.any { it.id == "0" })
    }

    @Test
    fun `all 8 named theme presets plus system resolve cleanly`() {
        assertEquals(9, ThemePreset.entries.size)
        ThemePreset.entries.forEach { preset ->
            val p = paletteForPreset(preset, systemIsDark = true)
            assertNotNull(p.background)
            assertNotNull(p.accent)
        }
        val lightSystem = paletteForPreset(ThemePreset.SYSTEM, systemIsDark = false)
        assertFalse(lightSystem.isDark)
        assertEquals(ThemePreset.ROYAL_PINK, ThemePreset.fromId("royal_pink"))
        assertEquals(ThemePreset.EMERALD_SOFT, ThemePreset.fromId("unknown_id"))
    }
}
