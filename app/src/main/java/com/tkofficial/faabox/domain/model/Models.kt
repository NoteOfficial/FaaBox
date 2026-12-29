package com.tkofficial.faabox.domain.model

data class MediaItem(
    val id: String,
    val type: String,
    val title: String,
    val description: String? = null,
    val releaseDate: String? = null,
    val durationSeconds: Int? = null,
    val genres: List<String> = emptyList(),
    val country: String? = null,
    val imdbRating: Double? = null,
    val posterUrl: String? = null,
    val detailPath: String = "",
    val hasResource: Boolean = false,
    val subtitleLanguages: List<String> = emptyList()
) {
    val year: String?
        get() = releaseDate?.take(4)?.takeIf { it.length == 4 && it.all(Char::isDigit) }

    val formattedRating: String?
        get() = imdbRating?.takeIf { it > 0.0 }?.let { String.format(java.util.Locale.US, "%.1f", it) }

    val formattedDuration: String?
        get() = durationSeconds?.takeIf { it > 0 }?.let { secs ->
            val h = secs / 3600
            val m = (secs % 3600) / 60
            when {
                h > 0 && m > 0 -> "${h}h ${m}m"
                h > 0 -> "${h}h"
                m > 0 -> "${m}m"
                else -> "${secs}s"
            }
        }

    val isSeries: Boolean
        get() = type.equals("series", ignoreCase = true) || type.equals("tv", ignoreCase = true)
}

data class HomeRail(
    val id: String,
    val titleKey: String,
    val items: List<MediaItem>
)

data class HomeFeed(
    val heroItems: List<MediaItem>,
    val hotSearches: List<String>,
    val rails: List<HomeRail>,
    val availableGenres: List<String>,
    val isFromCache: Boolean = false,
    val fetchedAtMillis: Long = System.currentTimeMillis()
)

data class PageInfo(
    val page: Int = 1,
    val perPage: Int = 20,
    val total: Int = 0,
    val hasMore: Boolean = false
)

data class PagedMediaResult(
    val items: List<MediaItem>,
    val pageInfo: PageInfo
)

data class StaffMember(
    val id: String,
    val name: String,
    val character: String? = null,
    val photoUrl: String? = null
)

data class StaffDetail(
    val id: String,
    val name: String,
    val roles: List<String> = emptyList(),
    val bio: String? = null,
    val photoUrl: String? = null,
    val works: List<MediaItem> = emptyList()
)

data class DubOption(
    val subjectId: String,
    val languageName: String,
    val languageCode: String,
    val isOriginal: Boolean,
    val detailPath: String
)

data class SeasonInfo(
    val seasonNumber: Int,
    val maxEpisode: Int,
    val episodes: List<Int>,
    val resolutions: List<Int>
)

data class TitleDetail(
    val media: MediaItem,
    val seasons: List<SeasonInfo> = emptyList(),
    val cast: List<StaffMember> = emptyList(),
    val dubs: List<DubOption> = emptyList()
)

data class StreamOption(
    val id: String,
    val format: String,
    val resolution: String,
    val resolutionNum: Int,
    val codec: String?,
    val sizeBytes: Long?,
    val durationSeconds: Int?,
    val vipLocked: Boolean,
    val url: String
)

data class StreamVerification(
    val id: String,
    val hasResource: Boolean,
    val vipLocked: Boolean,
    val maxResolution: Int,
    val bestStream: StreamOption?,
    val streams: List<StreamOption>,
    val hasDashOrHls: Boolean,
    val isDirectMediaVerified: Boolean
)

data class SearchSuggestion(
    val word: String,
    val type: Int = 0
)

data class ApiHealth(
    val isOnline: Boolean,
    val statusText: String,
    val timestamp: String? = null,
    val checkedAtMillis: Long = System.currentTimeMillis()
)

data class BrowseFilters(
    val genre: String? = null,
    val country: String? = null,
    val year: String? = null,
    val sort: String = "popular"
) {
    val activeCount: Int
        get() = listOfNotNull(genre, country, year).size + if (sort != "popular") 1 else 0
}
