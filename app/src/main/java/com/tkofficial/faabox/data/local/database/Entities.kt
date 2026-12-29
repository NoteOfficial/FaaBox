package com.tkofficial.faabox.data.local.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val type: String,
    val title: String,
    val description: String?,
    val releaseDate: String?,
    val durationSeconds: Int?,
    val genresCsv: String,
    val country: String?,
    val imdbRating: Double?,
    val posterUrl: String?,
    val detailPath: String,
    val hasResource: Boolean,
    val addedAtMillis: Long
)

@Entity(tableName = "watch_history")
data class WatchHistoryEntity(
    @PrimaryKey val id: String,
    val type: String,
    val title: String,
    val posterUrl: String?,
    val year: String?,
    val positionMs: Long,
    val durationMs: Long,
    val season: Int = 0,
    val episode: Int = 0,
    val completed: Boolean = false,
    val updatedAtMillis: Long
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val timestampMillis: Long
)

@Entity(tableName = "download_tasks")
data class DownloadTaskEntity(
    @PrimaryKey val id: String,
    val mediaId: String,
    val title: String,
    val posterUrl: String?,
    val status: String,
    val progressPercent: Int,
    val totalBytes: Long,
    val downloadedBytes: Long,
    val localFilePath: String?,
    val updatedAtMillis: Long
)

@Entity(tableName = "api_cache")
data class ApiCacheEntity(
    @PrimaryKey val cacheKey: String,
    val payloadJson: String,
    val updatedAtMillis: Long
)
