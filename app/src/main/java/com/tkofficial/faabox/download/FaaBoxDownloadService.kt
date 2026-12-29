package com.tkofficial.faabox.download

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.tkofficial.faabox.FaaBoxApplication
import com.tkofficial.faabox.core.network.DiagnosticLog
import com.tkofficial.faabox.data.local.database.DownloadTaskEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class FaaBoxDownloadService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeJobs = ConcurrentHashMap<String, Job>()
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: run {
            stopSelf(startId)
            return START_NOT_STICKY
        }
        val taskId = intent.getStringExtra(EXTRA_TASK_ID) ?: run {
            if (action == ACTION_START) {
                startForegroundSafe("FaaBox", 0)
                stopIfIdle()
            }
            return START_NOT_STICKY
        }

        when (action) {
            ACTION_START -> {
                val title = intent.getStringExtra(EXTRA_TITLE) ?: "Video"
                startForegroundSafe(title, 0)
                val mediaId = intent.getStringExtra(EXTRA_MEDIA_ID)
                val poster = intent.getStringExtra(EXTRA_POSTER)
                val url = intent.getStringExtra(EXTRA_URL)
                val season = intent.getIntExtra(EXTRA_SEASON, 0)
                val episode = intent.getIntExtra(EXTRA_EPISODE, 0)
                if (mediaId.isNullOrBlank() || url.isNullOrBlank()) {
                    stopIfIdle()
                    return START_NOT_STICKY
                }
                launchDownload(taskId, mediaId, title, poster, url, season, episode)
            }
            ACTION_PAUSE -> {
                activeJobs.remove(taskId)?.cancel()
                scope.launch { updateStatus(taskId, DownloadStatus.PAUSED) }
                stopIfIdle()
            }
            ACTION_CANCEL -> {
                activeJobs.remove(taskId)?.cancel()
                scope.launch {
                    val app = application as? FaaBoxApplication ?: return@launch
                    val dao = app.container.database.downloadTaskDao()
                    val existing = dao.getById(taskId) ?: return@launch
                    existing.localFilePath?.let { runCatching { File("$it.part").delete() } }
                    dao.upsert(
                        existing.copy(
                            status = DownloadStatus.CANCELLED.name,
                            updatedAtMillis = System.currentTimeMillis()
                        )
                    )
                }
                stopIfIdle()
            }
        }
        return START_NOT_STICKY
    }

    private fun launchDownload(
        taskId: String,
        mediaId: String,
        title: String,
        poster: String?,
        url: String,
        season: Int,
        episode: Int
    ) {
        if (activeJobs.containsKey(taskId)) return
        val app = application as FaaBoxApplication
        val dao = app.container.database.downloadTaskDao()
        val downloadDir = File(filesDir, "downloads").apply { mkdirs() }
        val suffix = if (season > 0 && episode > 0) "_S${season}E${episode}" else ""
        val finalFile = File(downloadDir, "${MediaFileValidator.sanitizeFileName(title)}_${mediaId.takeLast(6)}$suffix.mp4")
        val partFile = File(finalFile.absolutePath + ".part")

        val job = scope.launch {
            try {
                val existingBytes = if (partFile.exists()) partFile.length() else 0L
                dao.upsert(
                    DownloadTaskEntity(
                        id = taskId,
                        mediaId = mediaId,
                        title = title,
                        posterUrl = poster,
                        status = DownloadStatus.PREPARING.name,
                        progressPercent = 0,
                        totalBytes = 0L,
                        downloadedBytes = existingBytes,
                        localFilePath = finalFile.absolutePath,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )

                // Check free storage (require at least 10 MB cushion)
                if (downloadDir.usableSpace < 10L * 1024L * 1024L) {
                    DiagnosticLog.record("DL_ERR", "Insufficient storage for $taskId")
                    updateStatus(taskId, DownloadStatus.FAILED)
                    return@launch
                }

                val reqBuilder = Request.Builder()
                    .url(url)
                    .header("User-Agent", "FaaBox-Android/1.0")
                if (existingBytes > 0L) {
                    reqBuilder.header("Range", "bytes=$existingBytes-")
                }

                client.newCall(reqBuilder.build()).execute().use { resp ->
                    val code = resp.code
                    val body = resp.body
                    val contentType = resp.header("Content-Type")
                    if (!resp.isSuccessful || body == null) {
                        DiagnosticLog.record("DL_ERR", "HTTP $code for $taskId")
                        updateStatus(taskId, DownloadStatus.FAILED)
                        return@launch
                    }
                    if (!MediaFileValidator.isAllowedVideoMime(contentType)) {
                        DiagnosticLog.record("DL_ERR", "Rejected non-video MIME: $contentType")
                        updateStatus(taskId, DownloadStatus.FAILED)
                        return@launch
                    }

                    val resumed = code == 206 && existingBytes > 0L
                    val contentLen = body.contentLength().coerceAtLeast(0L)
                    val totalBytes = if (resumed) existingBytes + contentLen else contentLen
                    var downloaded = if (resumed) existingBytes else 0L
                    var lastReportTime = System.currentTimeMillis()
                    var bytesSinceReport = 0L

                    val headerBuf = ByteArray(16)
                    var headerRead = 0
                    var headerChecked = resumed

                    body.byteStream().use { input ->
                        val outStream = if (resumed) null else FileOutputStream(partFile, false)
                        val raf = if (resumed) RandomAccessFile(partFile, "rw").apply { seek(existingBytes) } else null
                        try {
                            val buffer = ByteArray(16 * 1024)
                            while (true) {
                                val read = input.read(buffer)
                                if (read == -1) break
                                if (!headerChecked) {
                                    val copyCount = minOf(read, headerBuf.size - headerRead)
                                    System.arraycopy(buffer, 0, headerBuf, headerRead, copyCount)
                                    headerRead += copyCount
                                    if (headerRead >= 12) {
                                        if (!MediaFileValidator.isValidVideoHeader(headerBuf, headerRead)) {
                                            partFile.delete()
                                            DiagnosticLog.record("DL_ERR", "Invalid video header for $taskId")
                                            updateStatus(taskId, DownloadStatus.FAILED)
                                            return@launch
                                        }
                                        headerChecked = true
                                    }
                                }
                                if (raf != null) raf.write(buffer, 0, read) else outStream?.write(buffer, 0, read)
                                downloaded += read
                                bytesSinceReport += read

                                val now = System.currentTimeMillis()
                                if (now - lastReportTime >= 400L) {
                                    val pct = if (totalBytes > 0L) ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 99) else 0
                                    val speed = ((bytesSinceReport * 1000L) / (now - lastReportTime).coerceAtLeast(1L))
                                    dao.upsert(
                                        DownloadTaskEntity(
                                            id = taskId,
                                            mediaId = mediaId,
                                            title = title,
                                            posterUrl = poster,
                                            status = DownloadStatus.DOWNLOADING.name,
                                            progressPercent = pct,
                                            totalBytes = totalBytes,
                                            downloadedBytes = downloaded,
                                            localFilePath = finalFile.absolutePath,
                                            updatedAtMillis = now
                                        )
                                    )
                                    updateNotification(title, pct, MediaFileValidator.formatSpeed(speed))
                                    lastReportTime = now
                                    bytesSinceReport = 0L
                                }
                            }
                        } finally {
                            outStream?.close()
                            raf?.close()
                        }
                    }

                    // Validate final file before atomic rename
                    if (!MediaFileValidator.isValidVideoFile(partFile)) {
                        partFile.delete()
                        DiagnosticLog.record("DL_ERR", "Final file failed MP4 header validation")
                        updateStatus(taskId, DownloadStatus.FAILED)
                        return@launch
                    }
                    if (finalFile.exists()) finalFile.delete()
                    val renamed = partFile.renameTo(finalFile)
                    if (!renamed) {
                        partFile.copyTo(finalFile, overwrite = true)
                        partFile.delete()
                    }
                    dao.upsert(
                        DownloadTaskEntity(
                            id = taskId,
                            mediaId = mediaId,
                            title = title,
                            posterUrl = poster,
                            status = DownloadStatus.COMPLETED.name,
                            progressPercent = 100,
                            totalBytes = finalFile.length(),
                            downloadedBytes = finalFile.length(),
                            localFilePath = finalFile.absolutePath,
                            updatedAtMillis = System.currentTimeMillis()
                        )
                    )
                    DiagnosticLog.record("DL_OK", "Completed $title (${MediaFileValidator.formatBytes(finalFile.length())})")
                    notifyCompleted(title)
                }
            } catch (_: CancellationException) {
                // Status already set to PAUSED/CANCELLED by caller
            } catch (e: Exception) {
                DiagnosticLog.record("DL_ERR", "${e.javaClass.simpleName}: ${e.message}")
                updateStatus(taskId, DownloadStatus.FAILED)
            } finally {
                activeJobs.remove(taskId)
                stopIfIdle()
            }
        }
        activeJobs[taskId] = job
    }

    private suspend fun updateStatus(taskId: String, status: DownloadStatus) {
        val dao = (application as FaaBoxApplication).container.database.downloadTaskDao()
        val existing = dao.getById(taskId) ?: return
        dao.upsert(existing.copy(status = status.name, updatedAtMillis = System.currentTimeMillis()))
    }

    private fun stopIfIdle() {
        if (activeJobs.isEmpty()) {
            runCatching { stopForeground(STOP_FOREGROUND_DETACH) }
            runCatching { stopSelf() }
        }
    }

    private fun canPostNotifications(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else true

    private fun startForegroundSafe(title: String, progress: Int) {
        val notif = buildProgressNotification(title, progress, null)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIF_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
            } else {
                startForeground(NOTIF_ID, notif)
            }
        }.onFailure { err ->
            DiagnosticLog.record("DL_FGS_ERR", "${err.javaClass.simpleName}: ${err.message}")
        }
    }

    private fun updateNotification(title: String, progress: Int, speedLabel: String?) {
        if (!canPostNotifications()) return
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        runCatching {
            nm.notify(NOTIF_ID, buildProgressNotification(title, progress, speedLabel))
        }
    }

    private fun notifyCompleted(title: String) {
        if (!canPostNotifications()) return
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val notif = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(title)
            .setContentText(getString(R.string.download_status_completed))
            .setAutoCancel(true)
            .build()
        runCatching {
            nm.notify((System.currentTimeMillis() % 10000).toInt() + 2000, notif)
        }
    }

    private fun buildProgressNotification(title: String, progress: Int, speedLabel: String?) =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(title)
            .setContentText(speedLabel ?: "$progress%")
            .setProgress(100, progress, progress == 0)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            runCatching {
                if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                    nm.createNotificationChannel(
                        NotificationChannel(
                            CHANNEL_ID,
                            "FaaBox Downloads",
                            NotificationManager.IMPORTANCE_LOW
                        ).apply { description = "Shows progress for active FaaBox media downloads" }
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "faabox_downloads"
        private const val NOTIF_ID = 1042
        const val ACTION_START = "com.tkofficial.faabox.DL_START"
        const val ACTION_PAUSE = "com.tkofficial.faabox.DL_PAUSE"
        const val ACTION_CANCEL = "com.tkofficial.faabox.DL_CANCEL"
        const val EXTRA_TASK_ID = "task_id"
        const val EXTRA_MEDIA_ID = "media_id"
        const val EXTRA_TITLE = "title"
        const val EXTRA_POSTER = "poster"
        const val EXTRA_URL = "url"
        const val EXTRA_SEASON = "season"
        const val EXTRA_EPISODE = "episode"
    }
}
