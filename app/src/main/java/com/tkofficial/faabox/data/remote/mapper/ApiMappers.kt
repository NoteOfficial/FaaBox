package com.tkofficial.faabox.data.remote.mapper

import com.tkofficial.faabox.data.local.database.FavoriteEntity
import com.tkofficial.faabox.data.local.database.WatchHistoryEntity
import com.tkofficial.faabox.data.remote.dto.DubDto
import com.tkofficial.faabox.data.remote.dto.HomeDataDto
import com.tkofficial.faabox.data.remote.dto.MediaItemDto
import com.tkofficial.faabox.data.remote.dto.PageInfoDto
import com.tkofficial.faabox.data.remote.dto.SeasonDto
import com.tkofficial.faabox.data.remote.dto.StarDto
import com.tkofficial.faabox.data.remote.dto.StreamItemDto
import com.tkofficial.faabox.data.remote.dto.StreamsDataDto
import com.tkofficial.faabox.data.remote.dto.TitleDetailDataDto
import com.tkofficial.faabox.data.remote.dto.TrendingDataDto
import com.tkofficial.faabox.domain.model.DubOption
import com.tkofficial.faabox.domain.model.HomeFeed
import com.tkofficial.faabox.domain.model.HomeRail
import com.tkofficial.faabox.domain.model.MediaItem
import com.tkofficial.faabox.domain.model.PageInfo
import com.tkofficial.faabox.domain.model.SeasonInfo
import com.tkofficial.faabox.domain.model.StaffMember
import com.tkofficial.faabox.domain.model.StreamOption
import com.tkofficial.faabox.domain.model.StreamVerification
import com.tkofficial.faabox.domain.model.TitleDetail

fun MediaItemDto.toDomainOrNull(): MediaItem? {
    val cleanId = id?.trim().orEmpty()
    val cleanTitle = title?.trim().orEmpty()
    val cleanType = type?.trim().orEmpty()
    if (cleanId.isEmpty() || cleanId == "0" || cleanTitle.isEmpty()) return null
    if (cleanType.equals("other", ignoreCase = true)) return null

    return MediaItem(
        id = cleanId,
        type = cleanType.ifEmpty { "movie" },
        title = cleanTitle,
        description = description?.trim()?.takeIf { it.isNotEmpty() },
        releaseDate = releaseDate?.trim()?.takeIf { it.isNotEmpty() },
        durationSeconds = durationSeconds?.takeIf { it > 0 },
        genres = genre.orEmpty().map { it.trim() }.filter { it.isNotEmpty() },
        country = country?.trim()?.takeIf { it.isNotEmpty() },
        imdbRating = imdbRating?.takeIf { it > 0.0 },
        posterUrl = poster?.trim()?.takeIf { it.startsWith("http") },
        detailPath = detailPath?.trim().orEmpty(),
        hasResource = hasResource == true,
        subtitleLanguages = subtitleLanguages.orEmpty().map { it.trim() }.filter { it.isNotEmpty() }
    )
}

fun PageInfoDto?.toDomain(): PageInfo = PageInfo(
    page = this?.page ?: 1,
    perPage = this?.perPage ?: 20,
    total = this?.total ?: 0,
    hasMore = this?.hasMore == true
)

fun StarDto.toDomainOrNull(): StaffMember? {
    val cleanId = id?.trim().orEmpty()
    val cleanName = name?.trim().orEmpty()
    if (cleanId.isEmpty() || cleanName.isEmpty()) return null
    return StaffMember(
        id = cleanId,
        name = cleanName,
        character = character?.trim()?.takeIf { it.isNotEmpty() },
        photoUrl = photo?.trim()?.takeIf { it.startsWith("http") }
    )
}

fun DubDto.toDomainOrNull(): DubOption? {
    val cleanId = subjectId?.trim().orEmpty()
    val cleanName = lanName?.trim().orEmpty()
    if (cleanId.isEmpty() || cleanName.isEmpty()) return null
    return DubOption(
        subjectId = cleanId,
        languageName = cleanName,
        languageCode = lanCode?.trim().orEmpty(),
        isOriginal = original == true,
        detailPath = detailPath?.trim().orEmpty()
    )
}

fun SeasonDto.toDomainOrNull(): SeasonInfo? {
    val num = season ?: return null
    if (num <= 0) return null
    val eps = episodes.orEmpty().filter { it > 0 }.ifEmpty {
        val max = maxEpisode ?: 0
        if (max > 0) (1..max).toList() else emptyList()
    }
    return SeasonInfo(
        seasonNumber = num,
        maxEpisode = maxEpisode ?: eps.size,
        episodes = eps,
        resolutions = resolutions.orEmpty().filter { it > 0 }
    )
}

fun TitleDetailDataDto.toDomainOrNull(): TitleDetail? {
    val media = title?.toDomainOrNull() ?: return null
    return TitleDetail(
        media = media,
        seasons = seasons.orEmpty().mapNotNull { it.toDomainOrNull() },
        cast = stars.orEmpty().mapNotNull { it.toDomainOrNull() },
        dubs = dubs.orEmpty().mapNotNull { it.toDomainOrNull() }
    )
}

fun StreamItemDto.toDomainOrNull(): StreamOption? {
    val cleanUrl = url?.trim().orEmpty()
    if (cleanUrl.isEmpty()) return null
    return StreamOption(
        id = id.orEmpty(),
        format = format?.trim()?.ifEmpty { "MP4" } ?: "MP4",
        resolution = resolution?.trim().orEmpty(),
        resolutionNum = resolutionNum ?: 0,
        codec = codec?.trim()?.takeIf { it.isNotEmpty() },
        sizeBytes = sizeBytes?.takeIf { it > 0 },
        durationSeconds = durationSeconds?.takeIf { it > 0 },
        vipLocked = vipLocked == true,
        url = cleanUrl
    )
}

fun StreamsDataDto.toDomain(): StreamVerification {
    val options = streams.orEmpty().mapNotNull { it.toDomainOrNull() }
    val best = bestStream?.toDomainOrNull() ?: options.firstOrNull()
    val cleanId = id.orEmpty()
    val canStreamDirect = hasResource == true && vipLocked != true && cleanId.isNotBlank()
    val verifiedMediaOption = if (canStreamDirect) {
        StreamOption(
            id = "media_direct",
            format = best?.format ?: "MP4",
            resolution = best?.resolution?.ifBlank { "Adaptive" } ?: "Adaptive",
            resolutionNum = best?.resolutionNum ?: 0,
            codec = best?.codec ?: "h264",
            sizeBytes = best?.sizeBytes,
            durationSeconds = best?.durationSeconds,
            vipLocked = false,
            url = com.tkofficial.faabox.core.config.FaaBoxConfig.verifiedMediaUrl(
                id = cleanId,
                season = season ?: 0,
                episode = episode ?: 0
            )
        )
    } else null

    return StreamVerification(
        id = cleanId,
        hasResource = hasResource == true,
        vipLocked = vipLocked == true,
        maxResolution = maxResolution ?: 0,
        bestStream = verifiedMediaOption ?: best,
        streams = if (verifiedMediaOption != null) listOf(verifiedMediaOption) + options else options,
        hasDashOrHls = dash.orEmpty().isNotEmpty() || hls.orEmpty().isNotEmpty(),
        isDirectMediaVerified = verifiedMediaOption != null
    )
}

fun buildHomeFeed(
    home: HomeDataDto?,
    trending: TrendingDataDto?,
    isFromCache: Boolean = false
): HomeFeed {
    val trendingItems = trending?.categories
        .orEmpty()
        .flatMap { it.items.orEmpty() }
        .mapNotNull { it.toDomainOrNull() }
        .distinctBy { it.id }

    val homeSectionsClean = home?.sections.orEmpty().mapNotNull { sec ->
        val valid = sec.items.orEmpty().mapNotNull { it.toDomainOrNull() }.distinctBy { it.id }
        valid.takeIf { it.size >= 3 }
    }

    val allItems = (trendingItems + homeSectionsClean.flatten()).distinctBy { it.id }
    val heroItems = allItems
        .filter { !it.posterUrl.isNullOrBlank() }
        .sortedByDescending { (it.imdbRating ?: 0.0) + if (it.hasResource) 1.0 else 0.0 }
        .take(6)

    val rails = mutableListOf<HomeRail>()
    if (trendingItems.isNotEmpty()) {
        rails += HomeRail("trending", "trending_now", trendingItems.take(18))
    }

    val labelKeys = listOf("featured_picks", "hot_movies", "top_series", "fresh_releases", "more_to_explore")
    var keyIdx = 0
    homeSectionsClean.forEachIndexed { idx, items ->
        val withPosters = items.filter { !it.posterUrl.isNullOrBlank() }
        if (withPosters.size >= 4 && keyIdx < labelKeys.size) {
            val existingFirstIds = rails.map { it.items.firstOrNull()?.id }.toSet()
            if (withPosters.firstOrNull()?.id !in existingFirstIds) {
                rails += HomeRail("section_$idx", labelKeys[keyIdx], withPosters.take(18))
                keyIdx++
            }
        }
    }

    val availableGenres = allItems
        .flatMap { it.genres }
        .map { it.replaceFirstChar(Char::uppercase) }
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .map { it.key }
        .take(12)

    return HomeFeed(
        heroItems = heroItems,
        hotSearches = trending?.hotSearches.orEmpty().filter { it.isNotBlank() }.take(10),
        rails = rails,
        availableGenres = availableGenres,
        isFromCache = isFromCache
    )
}

fun MediaItem.toFavoriteEntity(): FavoriteEntity = FavoriteEntity(
    id = id,
    type = type,
    title = title,
    description = description,
    releaseDate = releaseDate,
    durationSeconds = durationSeconds,
    genresCsv = genres.joinToString(","),
    country = country,
    imdbRating = imdbRating,
    posterUrl = posterUrl,
    detailPath = detailPath,
    hasResource = hasResource,
    addedAtMillis = System.currentTimeMillis()
)

fun FavoriteEntity.toDomain(): MediaItem = MediaItem(
    id = id,
    type = type,
    title = title,
    description = description,
    releaseDate = releaseDate,
    durationSeconds = durationSeconds,
    genres = genresCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
    country = country,
    imdbRating = imdbRating,
    posterUrl = posterUrl,
    detailPath = detailPath,
    hasResource = hasResource
)

fun WatchHistoryEntity.toDomain(): MediaItem = MediaItem(
    id = id,
    type = type,
    title = title,
    posterUrl = posterUrl,
    releaseDate = year,
    hasResource = true
)
