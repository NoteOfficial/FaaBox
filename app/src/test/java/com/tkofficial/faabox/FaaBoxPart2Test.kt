package com.tkofficial.faabox

import com.tkofficial.faabox.core.network.DiagnosticLog
import com.tkofficial.faabox.data.remote.dto.StreamItemDto
import com.tkofficial.faabox.data.remote.dto.StreamsDataDto
import com.tkofficial.faabox.data.remote.mapper.toDomain
import com.tkofficial.faabox.download.DownloadStatus
import com.tkofficial.faabox.download.MediaFileValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FaaBoxPart2Test {

    @Test
    fun `media file validator accepts mp4 ftyp and webm ebml headers and rejects html`() {
        val mp4Header = byteArrayOf(0, 0, 0, 0x20, 'f'.code.toByte(), 't'.code.toByte(), 'y'.code.toByte(), 'p'.code.toByte(), 'i'.code.toByte(), 's'.code.toByte(), 'o'.code.toByte(), 'm'.code.toByte())
        val webmHeader = byteArrayOf(0x1A, 0x45, 0xDF.toByte(), 0xA3.toByte(), 0, 0, 0, 0, 0, 0, 0, 0)
        val htmlHeader = "<!doctype html><html>".toByteArray()
        val jsonHeader = """{"ok":false,"error":{}}""".toByteArray()

        assertTrue(MediaFileValidator.isValidVideoHeader(mp4Header, mp4Header.size))
        assertTrue(MediaFileValidator.isValidVideoHeader(webmHeader, webmHeader.size))
        assertFalse(MediaFileValidator.isValidVideoHeader(htmlHeader, htmlHeader.size))
        assertFalse(MediaFileValidator.isValidVideoHeader(jsonHeader, jsonHeader.size))
    }

    @Test
    fun `mime validator rejects html and json and accepts video mp4`() {
        assertTrue(MediaFileValidator.isAllowedVideoMime("video/mp4"))
        assertTrue(MediaFileValidator.isAllowedVideoMime("video/webm; codecs=vp9"))
        assertFalse(MediaFileValidator.isAllowedVideoMime("text/html; charset=utf-8"))
        assertFalse(MediaFileValidator.isAllowedVideoMime("application/json"))
    }

    @Test
    fun `stream verification gates vipLocked and no-resource titles`() {
        val unlocked = StreamsDataDto(
            id = "6207982430134357800",
            season = 1,
            episode = 1,
            hasResource = true,
            vipLocked = false,
            bestStream = StreamItemDto(id = "1", format = "MP4", url = "https://mrtkmovieapi.tk-anis18.workers.dev/api/player/1")
        ).toDomain()
        assertTrue(unlocked.isDirectMediaVerified)
        assertTrue(unlocked.bestStream?.url?.contains("/api/media/") == true)

        val locked = StreamsDataDto(
            id = "123",
            hasResource = true,
            vipLocked = true
        ).toDomain()
        assertFalse(locked.isDirectMediaVerified)

        val empty = StreamsDataDto(
            id = "123",
            hasResource = false,
            vipLocked = false
        ).toDomain()
        assertFalse(empty.isDirectMediaVerified)
    }

    @Test
    fun `diagnostic log redacts query strings`() {
        val redacted = DiagnosticLog.sanitize("GET https://example.com/api/image?u=SECRET_TOKEN&sig=999 failed")
        assertFalse(redacted.contains("SECRET_TOKEN"))
        assertTrue(redacted.contains("<redacted>"))
    }

    @Test
    fun `download status parsing handles unknown safely`() {
        assertEquals(DownloadStatus.COMPLETED, DownloadStatus.fromString("COMPLETED"))
        assertEquals(DownloadStatus.PAUSED, DownloadStatus.fromString("paused"))
        assertEquals(DownloadStatus.FAILED, DownloadStatus.fromString("UNKNOWN_STATE"))
    }
}
