package com.tkofficial.faabox.download

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.tkofficial.faabox.core.config.FaaBoxConfig
import com.tkofficial.faabox.core.network.DiagnosticLog
import com.tkofficial.faabox.data.local.database.DownloadTaskDao
import com.tkofficial.faabox.data.local.database.DownloadTaskEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class DownloadController(
    private val context: Context,
    private val dao: DownloadTaskDao
) {
    fun taskIdFor(mediaId: String, season: Int = 0, episode: Int = 0): String =
        "${mediaId}_s${season}_e${episode}"

    suspend fun enqueue(
        mediaId: String,
        title: String,
        posterUrl: String?,
        season: Int = 0,
        episode: Int = 0
    ): Boolean {
        if (mediaId.isBlank()) return false
        val id = taskIdFor(mediaId, season, episode)
        val existing = withContext(Dispatchers.IO) { dao.getById(id) }
        if (existing?.status == DownloadStatus.COMPLETED.name &&
            existing.localFilePath?.let { runCatching { File(it).exists() }.getOrDefault(false) } == true
        ) {
            return false // Duplicate already saved
        }
        val url = FaaBoxConfig.verifiedMediaUrl(mediaId, season, episode)
        val intent = Intent(context, FaaBoxDownloadService::class.java).apply {
            action = FaaBoxDownloadService.ACTION_START
            putExtra(FaaBoxDownloadService.EXTRA_TASK_ID, id)
            putExtra(FaaBoxDownloadService.EXTRA_MEDIA_ID, mediaId)
            putExtra(FaaBoxDownloadService.EXTRA_TITLE, title)
            putExtra(FaaBoxDownloadService.EXTRA_POSTER, posterUrl)
            putExtra(FaaBoxDownloadService.EXTRA_URL, url)
            putExtra(FaaBoxDownloadService.EXTRA_SEASON, season)
            putExtra(FaaBoxDownloadService.EXTRA_EPISODE, episode)
        }
        val started = runCatching {
            ContextCompat.startForegroundService(context, intent)
        }.onFailure { err ->
            DiagnosticLog.record("DL_START_ERR", "${err.javaClass.simpleName}: ${err.message}")
        }.isSuccess
        return started
    }

    fun pause(taskId: String) {
        runCatching {
            context.startService(
                Intent(context, FaaBoxDownloadService::class.java).apply {
                    action = FaaBoxDownloadService.ACTION_PAUSE
                    putExtra(FaaBoxDownloadService.EXTRA_TASK_ID, taskId)
                }
            )
        }.onFailure { err ->
            DiagnosticLog.record("DL_PAUSE_ERR", "${err.javaClass.simpleName}: ${err.message}")
        }
    }

    suspend fun resume(entity: DownloadTaskEntity) {
        val seasonEpisodeRegex = Regex("_s(\\d+)_e(\\d+)$")
        val match = seasonEpisodeRegex.find(entity.id)
        val season = match?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
        val episode = match?.groupValues?.getOrNull(2)?.toIntOrNull() ?: 0
        enqueue(entity.mediaId, entity.title, entity.posterUrl, season, episode)
    }

    fun cancel(taskId: String) {
        runCatching {
            context.startService(
                Intent(context, FaaBoxDownloadService::class.java).apply {
                    action = FaaBoxDownloadService.ACTION_CANCEL
                    putExtra(FaaBoxDownloadService.EXTRA_TASK_ID, taskId)
                }
            )
        }.onFailure { err ->
            DiagnosticLog.record("DL_CANCEL_ERR", "${err.javaClass.simpleName}: ${err.message}")
        }
    }

    suspend fun delete(entity: DownloadTaskEntity) = withContext(Dispatchers.IO) {
        runCatching {
            entity.localFilePath?.let { path ->
                File(path).delete()
                File("$path.part").delete()
            }
            dao.deleteById(entity.id)
        }.onFailure { err ->
            DiagnosticLog.record("DL_DEL_ERR", "${err.javaClass.simpleName}: ${err.message}")
        }
    }

    suspend fun listLocalManagedFiles(): List<File> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, "downloads")
            if (!dir.exists()) return@runCatching emptyList()
            dir.listFiles()?.filter { it.isFile && !it.name.endsWith(".part") }.orEmpty()
        }.getOrDefault(emptyList())
    }
}
