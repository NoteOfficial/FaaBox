package com.tkofficial.faabox.data.repository

import android.content.Context
import android.net.Uri
import com.squareup.moshi.Moshi
import com.tkofficial.faabox.core.config.FaaBoxConfig
import com.tkofficial.faabox.data.local.database.ApiCacheEntity
import com.tkofficial.faabox.data.local.database.DownloadTaskEntity
import com.tkofficial.faabox.data.local.database.FaaBoxDatabase
import com.tkofficial.faabox.data.local.database.FavoriteEntity
import com.tkofficial.faabox.data.local.database.SearchHistoryEntity
import com.tkofficial.faabox.data.local.database.WatchHistoryEntity
import com.tkofficial.faabox.data.remote.api.FaaBoxApiService
import com.tkofficial.faabox.data.remote.dto.HomeDataDto
import com.tkofficial.faabox.data.remote.dto.TrendingDataDto
import com.tkofficial.faabox.data.remote.mapper.buildHomeFeed
import com.tkofficial.faabox.data.remote.mapper.toDomain
import com.tkofficial.faabox.data.remote.mapper.toDomainOrNull
import com.tkofficial.faabox.data.remote.mapper.toFavoriteEntity
import com.tkofficial.faabox.domain.model.ApiHealth
import com.tkofficial.faabox.domain.model.BrowseFilters
import com.tkofficial.faabox.domain.model.HomeFeed
import com.tkofficial.faabox.domain.model.MediaItem
import com.tkofficial.faabox.domain.model.PagedMediaResult
import com.tkofficial.faabox.domain.model.SearchSuggestion
import com.tkofficial.faabox.domain.model.StaffDetail
import com.tkofficial.faabox.domain.model.StreamVerification
import com.tkofficial.faabox.domain.model.TitleDetail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class FaaBoxRepository(
    private val context: Context,
    private val api: FaaBoxApiService,
    private val db: FaaBoxDatabase,
    private val moshi: Moshi
) {
    private val homeAdapter = moshi.adapter(HomeDataDto::class.java)
    private val trendingAdapter = moshi.adapter(TrendingDataDto::class.java)

    suspend fun checkHealth(): ApiHealth = withContext(Dispatchers.IO) {
        try {
            val res = api.getHealth()
            if (res.ok && res.data != null) {
                ApiHealth(
                    isOnline = true,
                    statusText = res.data.status ?: "ok",
                    timestamp = res.data.time
                )
            } else {
                ApiHealth(isOnline = false, statusText = res.error?.message ?: "error")
            }
        } catch (e: Exception) {
            ApiHealth(isOnline = false, statusText = e.localizedMessage ?: "unreachable")
        }
    }

    suspend fun loadHomeFeed(forceRefresh: Boolean = false): Result<HomeFeed> = withContext(Dispatchers.IO) {
        try {
            val (homeDto, trendingDto) = coroutineScope {
                val homeDef = async { runCatching { api.getHome().data }.getOrNull() }
                val trendDef = async { runCatching { api.getTrending().data }.getOrNull() }
                homeDef.await() to trendDef.await()
            }

            if (homeDto != null || trendingDto != null) {
                homeDto?.let {
                    db.apiCacheDao().upsert(
                        ApiCacheEntity(
                            FaaBoxConfig.HOME_CACHE_KEY,
                            homeAdapter.toJson(it),
                            System.currentTimeMillis()
                        )
                    )
                }
                trendingDto?.let {
                    db.apiCacheDao().upsert(
                        ApiCacheEntity(
                            FaaBoxConfig.TRENDING_CACHE_KEY,
                            trendingAdapter.toJson(it),
                            System.currentTimeMillis()
                        )
                    )
                }
                val feed = buildHomeFeed(homeDto, trendingDto, isFromCache = false)
                if (feed.rails.isNotEmpty() || feed.heroItems.isNotEmpty()) {
                    return@withContext Result.success(feed)
                }
            }
        } catch (_: Exception) {
            // Fall through to cache
        }

        // Offline / error fallback to cached JSON
        val cachedHome = db.apiCacheDao().getByKey(FaaBoxConfig.HOME_CACHE_KEY)?.payloadJson
            ?.let { runCatching { homeAdapter.fromJson(it) }.getOrNull() }
        val cachedTrend = db.apiCacheDao().getByKey(FaaBoxConfig.TRENDING_CACHE_KEY)?.payloadJson
            ?.let { runCatching { trendingAdapter.fromJson(it) }.getOrNull() }

        if (cachedHome != null || cachedTrend != null) {
            val feed = buildHomeFeed(cachedHome, cachedTrend, isFromCache = true)
            Result.success(feed)
        } else {
            Result.failure(Exception("Unable to load feed and no cache available"))
        }
    }

    suspend fun browse(filters: BrowseFilters, page: Int = 1): Result<PagedMediaResult> = withContext(Dispatchers.IO) {
        runCatching {
            val res = api.browse(
                genre = filters.genre,
                country = filters.country,
                year = filters.year,
                sort = filters.sort,
                page = page,
                perPage = 20
            )
            if (!res.ok || res.data == null) throw IllegalStateException(res.error?.message ?: "Browse failed")
            PagedMediaResult(
                items = res.data.items.orEmpty().mapNotNull { it.toDomainOrNull() },
                pageInfo = res.data.pageInfo.toDomain()
            )
        }
    }

    suspend fun search(query: String, page: Int = 1): Result<PagedMediaResult> = withContext(Dispatchers.IO) {
        runCatching {
            val res = api.search(query = query.trim(), page = page, perPage = 20)
            if (!res.ok || res.data == null) throw IllegalStateException(res.error?.message ?: "Search failed")
            PagedMediaResult(
                items = res.data.items.orEmpty().mapNotNull { it.toDomainOrNull() },
                pageInfo = res.data.pageInfo.toDomain()
            )
        }
    }

    suspend fun suggest(query: String): List<SearchSuggestion> = withContext(Dispatchers.IO) {
        if (query.trim().length < 2) return@withContext emptyList()
        runCatching {
            api.suggest(query.trim()).data?.items.orEmpty()
                .mapNotNull { dto -> dto.word?.trim()?.takeIf { it.isNotEmpty() }?.let { SearchSuggestion(it, dto.type ?: 0) } }
                .distinctBy { it.word.lowercase() }
                .take(8)
        }.getOrDefault(emptyList())
    }

    suspend fun getTitleDetail(id: String): Result<TitleDetail> = withContext(Dispatchers.IO) {
        runCatching {
            val res = api.getTitleDetail(id)
            val detail = res.data?.toDomainOrNull()
                ?: throw IllegalStateException(res.error?.message ?: "Title not found")
            detail
        }
    }

    suspend fun getRelated(id: String): List<MediaItem> = withContext(Dispatchers.IO) {
        runCatching {
            api.getRelated(id).data?.items.orEmpty().mapNotNull { it.toDomainOrNull() }
        }.getOrDefault(emptyList())
    }

    suspend fun verifyStream(id: String, season: Int = 0, episode: Int = 0): Result<StreamVerification> =
        withContext(Dispatchers.IO) {
            runCatching {
                val res = api.getStreams(id = id, season = season, episode = episode)
                val data = res.data ?: throw IllegalStateException(res.error?.message ?: "No stream data")
                data.toDomain()
            }
        }

    suspend fun getStaffDetail(id: String): Result<StaffDetail> = withContext(Dispatchers.IO) {
        runCatching {
            coroutineScope {
                val infoDef = async { api.getStaffDetail(id) }
                val worksDef = async { runCatching { api.getStaffWorks(id) }.getOrNull() }
                val info = infoDef.await().data ?: throw IllegalStateException("Staff not found")
                val works = worksDef.await()?.data?.items.orEmpty().mapNotNull { it.toDomainOrNull() }
                StaffDetail(
                    id = info.id ?: id,
                    name = info.name.orEmpty(),
                    roles = info.role.orEmpty(),
                    bio = info.bio?.trim()?.takeIf { it.isNotEmpty() },
                    photoUrl = info.photo?.trim()?.takeIf { it.startsWith("http") },
                    works = works
                )
            }
        }
    }

    // Favorites (My List)
    fun observeFavorites(): Flow<List<MediaItem>> =
        db.favoriteDao().observeAll().map { list -> list.map { it.toDomain() } }

    fun observeFavoriteCount(): Flow<Int> = db.favoriteDao().observeCount()

    fun observeIsFavorite(id: String): Flow<Boolean> = db.favoriteDao().observeIsFavorite(id)

    suspend fun toggleFavorite(item: MediaItem, currentlySaved: Boolean) {
        if (currentlySaved) {
            db.favoriteDao().deleteById(item.id)
        } else {
            db.favoriteDao().upsert(item.toFavoriteEntity())
        }
    }

    suspend fun removeFavorite(id: String) = db.favoriteDao().deleteById(id)

    // Watch History
    fun observeWatchHistory(): Flow<List<WatchHistoryEntity>> = db.watchHistoryDao().observeAll()
    fun observeContinueWatching(): Flow<List<WatchHistoryEntity>> = db.watchHistoryDao().observeContinueWatching()
    fun observeHistoryCount(): Flow<Int> = db.watchHistoryDao().observeCount()
    suspend fun getWatchProgress(id: String): WatchHistoryEntity? = db.watchHistoryDao().getById(id)
    suspend fun saveWatchProgress(
        id: String,
        type: String,
        title: String,
        posterUrl: String?,
        positionMs: Long,
        durationMs: Long,
        season: Int = 0,
        episode: Int = 0
    ) {
        val completed = durationMs > 0L && positionMs >= (durationMs * 0.9f)
        db.watchHistoryDao().upsert(
            WatchHistoryEntity(
                id = id,
                type = type,
                title = title,
                posterUrl = posterUrl,
                year = null,
                positionMs = positionMs.coerceAtLeast(0L),
                durationMs = durationMs.coerceAtLeast(0L),
                season = season,
                episode = episode,
                completed = completed,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }
    suspend fun removeHistoryItem(id: String) = db.watchHistoryDao().deleteById(id)
    suspend fun clearWatchHistory() = db.watchHistoryDao().clearAll()

    // Search History
    fun observeSearchHistory(): Flow<List<SearchHistoryEntity>> = db.searchHistoryDao().observeRecent()
    suspend fun recordSearch(query: String) {
        val clean = query.trim()
        if (clean.length >= 2) {
            db.searchHistoryDao().upsert(SearchHistoryEntity(clean, System.currentTimeMillis()))
        }
    }
    suspend fun deleteSearchQuery(query: String) = db.searchHistoryDao().deleteQuery(query)
    suspend fun clearSearchHistory() = db.searchHistoryDao().clearAll()

    // Downloads metadata
    fun observeDownloads(): Flow<List<DownloadTaskEntity>> = db.downloadTaskDao().observeAll()
    fun observeCompletedDownloadsCount(): Flow<Int> = db.downloadTaskDao().observeCompletedCount()

    // Cache management
    suspend fun estimateCacheBytes(): Long = withContext(Dispatchers.IO) {
        val cacheDir = context.cacheDir ?: return@withContext 0L
        dirSize(cacheDir)
    }

    suspend fun clearAllCache() = withContext(Dispatchers.IO) {
        db.apiCacheDao().clearAll()
        context.cacheDir?.let { deleteChildren(it) }
    }

    // Copy Photo Picker avatar into app-private storage so access persists without broad storage permissions
    suspend fun saveLocalAvatar(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val avatarsDir = File(context.filesDir, "avatars").apply { mkdirs() }
            val dest = File(avatarsDir, "profile_avatar.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output -> input.copyTo(output) }
            } ?: return@runCatching null
            Uri.fromFile(dest).toString() + "?t=${System.currentTimeMillis()}"
        }.getOrNull()
    }

    private fun dirSize(dir: File): Long {
        if (!dir.exists()) return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    private fun deleteChildren(dir: File) {
        dir.listFiles()?.forEach { child ->
            if (child.isDirectory) child.deleteRecursively() else child.delete()
        }
    }
}
