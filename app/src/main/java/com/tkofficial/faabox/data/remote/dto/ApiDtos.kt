package com.tkofficial.faabox.data.remote.dto

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ApiEnvelope<T>(
    val ok: Boolean = false,
    val data: T? = null,
    val error: ApiErrorDto? = null
)

@JsonClass(generateAdapter = true)
data class ApiErrorDto(
    val message: String? = null,
    val status: Int? = null
)

@JsonClass(generateAdapter = true)
data class HealthDataDto(
    val status: String? = null,
    val time: String? = null
)

@JsonClass(generateAdapter = true)
data class MediaItemDto(
    val id: String? = null,
    val type: String? = null,
    val title: String? = null,
    val description: String? = null,
    val releaseDate: String? = null,
    val durationSeconds: Int? = null,
    val genre: List<String>? = null,
    val country: String? = null,
    val imdbRating: Double? = null,
    val poster: String? = null,
    val detailPath: String? = null,
    val hasResource: Boolean? = null,
    val subtitleLanguages: List<String>? = null
)

@JsonClass(generateAdapter = true)
data class HomeSectionDto(
    val title: String? = null,
    val items: List<MediaItemDto>? = null
)

@JsonClass(generateAdapter = true)
data class HomeDataDto(
    val sections: List<HomeSectionDto>? = null
)

@JsonClass(generateAdapter = true)
data class TrendingCategoryDto(
    val name: String? = null,
    val items: List<MediaItemDto>? = null
)

@JsonClass(generateAdapter = true)
data class TrendingDataDto(
    val hotSearches: List<String>? = null,
    val categories: List<TrendingCategoryDto>? = null
)

@JsonClass(generateAdapter = true)
data class PageInfoDto(
    val page: Int? = null,
    val perPage: Int? = null,
    val total: Int? = null,
    val hasMore: Boolean? = null
)

@JsonClass(generateAdapter = true)
data class PagedItemsDataDto(
    val query: String? = null,
    val pageInfo: PageInfoDto? = null,
    val items: List<MediaItemDto>? = null
)

@JsonClass(generateAdapter = true)
data class SuggestItemDto(
    val type: Int? = null,
    val word: String? = null
)

@JsonClass(generateAdapter = true)
data class SuggestDataDto(
    val items: List<SuggestItemDto>? = null
)

@JsonClass(generateAdapter = true)
data class StarDto(
    val id: String? = null,
    val name: String? = null,
    val character: String? = null,
    val photo: String? = null
)

@JsonClass(generateAdapter = true)
data class DubDto(
    val subjectId: String? = null,
    val lanName: String? = null,
    val lanCode: String? = null,
    val original: Boolean? = null,
    val type: Int? = null,
    val detailPath: String? = null
)

@JsonClass(generateAdapter = true)
data class SeasonDto(
    val season: Int? = null,
    val maxEpisode: Int? = null,
    val episodes: List<Int>? = null,
    val resolutions: List<Int>? = null
)

@JsonClass(generateAdapter = true)
data class TitleDetailDataDto(
    val title: MediaItemDto? = null,
    val seasons: List<SeasonDto>? = null,
    val stars: List<StarDto>? = null,
    val dubs: List<DubDto>? = null
)

@JsonClass(generateAdapter = true)
data class SeasonsDataDto(
    val id: String? = null,
    val title: String? = null,
    val seasons: List<SeasonDto>? = null
)

@JsonClass(generateAdapter = true)
data class StaffDataDto(
    val id: String? = null,
    val name: String? = null,
    val role: List<String>? = null,
    val bio: String? = null,
    val photo: String? = null
)

@JsonClass(generateAdapter = true)
data class StreamItemDto(
    val id: String? = null,
    val format: String? = null,
    val resolution: String? = null,
    val resolutionNum: Int? = null,
    val codec: String? = null,
    val sizeBytes: Long? = null,
    val durationSeconds: Int? = null,
    val vipLocked: Boolean? = null,
    val url: String? = null
)

@JsonClass(generateAdapter = true)
data class StreamsDataDto(
    val id: String? = null,
    val detailPath: String? = null,
    val title: String? = null,
    val season: Int? = null,
    val episode: Int? = null,
    val hasResource: Boolean? = null,
    val vipLocked: Boolean? = null,
    val maxResolution: Int? = null,
    val bestStream: StreamItemDto? = null,
    val streams: List<StreamItemDto>? = null,
    val dash: List<StreamItemDto>? = null,
    val hls: List<StreamItemDto>? = null
)
