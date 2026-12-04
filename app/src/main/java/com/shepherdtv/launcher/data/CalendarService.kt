package com.shepherdtv.launcher.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class CalendarEvent(
    val title: String,
    val dateLabel: String,
    val sortKey: String
)

object CalendarService {
    suspend fun fetchUpcoming(icalUrl: String, limit: Int = 5): List<CalendarEvent> =
        withContext(Dispatchers.IO) {
            if (icalUrl.isBlank()) return@withContext emptyList()
            try {
                val conn = (URL(icalUrl.trim()).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 6000
                    readTimeout = 6000
                }
                if (conn.responseCode != 200) return@withContext emptyList()
                val text = conn.inputStream.bufferedReader().use { it.readText() }
                parseIcs(text, limit)
            } catch (_: Exception) {
                emptyList()
            }
        }

    fun parseIcs(raw: String, limit: Int = 5): List<CalendarEvent> {
        val todayKey = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
        val events = mutableListOf<CalendarEvent>()
        var inEvent = false
        var summary = ""
        var dtStart = ""

        for (rawLine in raw.lines()) {
            val line = rawLine.trim()
            when {
                line == "BEGIN:VEVENT" -> {
                    inEvent = true
                    summary = ""
                    dtStart = ""
                }
                line == "END:VEVENT" -> {
                    if (inEvent && summary.isNotBlank() && dtStart.length >= 8) {
                        val datePart = dtStart.take(8)
                        if (datePart >= todayKey) {
                            val formatted = formatDate(datePart, dtStart)
                            events.add(CalendarEvent(summary, formatted, dtStart))
                        }
                    }
                    inEvent = false
                }
                inEvent && line.startsWith("SUMMARY:") -> {
                    summary = line.removePrefix("SUMMARY:").replace("\\,", ",").trim()
                }
                inEvent && line.startsWith("DTSTART") -> {
                    dtStart = line.substringAfter(":").trim()
                }
            }
        }
        return events.sortedBy { it.sortKey }.take(limit)
    }

    private fun formatDate(datePart: String, rawDt: String): String {
        return try {
            val date = LocalDate.parse(datePart, DateTimeFormatter.BASIC_ISO_DATE)
            val dayStr = date.format(DateTimeFormatter.ofPattern("EEE, MMM d"))
            if (rawDt.contains("T") && rawDt.length >= 13) {
                val hh = rawDt.substring(9, 11).toIntOrNull() ?: 0
                val mm = rawDt.substring(11, 13).toIntOrNull() ?: 0
                "$dayStr • ${PgModeEvaluator.formatTime(hh, mm)}"
            } else {
                "$dayStr • All day"
            }
        } catch (_: Exception) {
            datePart
        }
    }
}
