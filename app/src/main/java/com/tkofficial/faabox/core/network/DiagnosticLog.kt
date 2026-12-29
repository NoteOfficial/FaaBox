package com.tkofficial.faabox.core.network

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CopyOnWriteArrayList

object DiagnosticLog {
    private const val MAX_ENTRIES = 80
    private val entries = CopyOnWriteArrayList<String>()
    private val fmt = SimpleDateFormat("HH:mm:ss", Locale.US)

    fun record(tag: String, message: String) {
        val clean = sanitize(message)
        val timestamp = synchronized(fmt) { fmt.format(Date()) }
        val line = "[$timestamp] $tag: $clean"
        entries.add(line)
        while (entries.size > MAX_ENTRIES) {
            runCatching { entries.removeAt(0) }
        }
    }

    fun snapshot(): String = if (entries.isEmpty()) {
        "No diagnostic entries recorded."
    } else {
        entries.joinToString("\n")
    }

    fun clear() = entries.clear()

    /** Strip query parameters from URLs to avoid leaking signed or sensitive links. */
    fun sanitize(raw: String): String =
        raw.replace(Regex("https?://[^\\s?]+\\?[^\\s]+")) { match ->
            match.value.substringBefore('?') + "?<redacted>"
        }.take(240)
}
