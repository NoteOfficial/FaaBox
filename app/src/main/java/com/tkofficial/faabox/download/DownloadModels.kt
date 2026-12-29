package com.tkofficial.faabox.download

import java.io.File
import java.io.FileInputStream
import java.util.Locale

enum class DownloadStatus {
    QUEUED,
    PREPARING,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    FAILED,
    CANCELLED;

    companion object {
        fun fromString(value: String?): DownloadStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: FAILED
    }
}

object MediaFileValidator {
    /**
     * Checks that the downloaded bytes start with a valid ISO BMFF / MP4 box header
     * (`ftyp` at byte offset 4..7) or common video container signature (WebM/EBML).
     * Rejects HTML pages, JSON error envelopes, and empty files.
     */
    fun isValidVideoHeader(header: ByteArray, bytesRead: Int): Boolean {
        if (bytesRead < 12) return false
        // ISO MP4/MOV: bytes 4..7 == 'f','t','y','p'
        if (header[4] == 'f'.code.toByte() &&
            header[5] == 't'.code.toByte() &&
            header[6] == 'y'.code.toByte() &&
            header[7] == 'p'.code.toByte()
        ) return true
        // WebM / Matroska EBML header: 0x1A 0x45 0xDF 0xA3
        if (header[0] == 0x1A.toByte() &&
            header[1] == 0x45.toByte() &&
            header[2] == 0xDF.toByte() &&
            header[3] == 0xA3.toByte()
        ) return true
        return false
    }

    fun isValidVideoFile(file: File): Boolean {
        if (!file.exists() || file.length() < 12L) return false
        return runCatching {
            val buf = ByteArray(16)
            val read = FileInputStream(file).use { it.read(buf) }
            isValidVideoHeader(buf, read)
        }.getOrDefault(false)
    }

    fun isAllowedVideoMime(contentType: String?): Boolean {
        val ct = contentType?.substringBefore(';')?.trim()?.lowercase(Locale.US).orEmpty()
        return ct.startsWith("video/") || ct == "application/octet-stream"
    }

    fun sanitizeFileName(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(64).ifBlank { "faabox_video" }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        return when {
            gb >= 1.0 -> String.format(Locale.US, "%.2f GB", gb)
            mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
            kb >= 1.0 -> String.format(Locale.US, "%.0f KB", kb)
            else -> "$bytes B"
        }
    }

    fun formatSpeed(bytesPerSecond: Long): String = "${formatBytes(bytesPerSecond)}/s"
}
