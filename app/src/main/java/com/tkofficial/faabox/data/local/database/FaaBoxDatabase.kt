package com.tkofficial.faabox.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FavoriteEntity::class,
        WatchHistoryEntity::class,
        SearchHistoryEntity::class,
        DownloadTaskEntity::class,
        ApiCacheEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FaaBoxDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun watchHistoryDao(): WatchHistoryDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun downloadTaskDao(): DownloadTaskDao
    abstract fun apiCacheDao(): ApiCacheDao

    companion object {
        private const val DB_NAME = "faabox_local.db"

        fun create(context: Context): FaaBoxDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                FaaBoxDatabase::class.java,
                DB_NAME
            ).build()
    }
}
