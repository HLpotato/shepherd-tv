package com.shepherdtv.launcher.data

import java.time.LocalTime

enum class ContentMode {
    FAMILY_PG,
    EVENING
}

object PgModeEvaluator {
    fun evaluate(settings: LauncherSettings, now: LocalTime = LocalTime.now()): ContentMode {
        return when (settings.manualModeOverride.uppercase()) {
            "FAMILY" -> ContentMode.FAMILY_PG
            "EVENING" -> ContentMode.EVENING
            else -> {
                if (!settings.pgScheduleEnabled) {
                    ContentMode.EVENING
                } else {
                    val start = LocalTime.of(settings.pgStartHour, settings.pgStartMinute)
                    val end = LocalTime.of(settings.pgEndHour, settings.pgEndMinute)
                    val inPgWindow = if (start <= end) {
                        !now.isBefore(start) && now.isBefore(end)
                    } else {
                        !now.isBefore(start) || now.isBefore(end)
                    }
                    if (inPgWindow) ContentMode.FAMILY_PG else ContentMode.EVENING
                }
            }
        }
    }

    fun formatTime(hour: Int, minute: Int): String {
        val h12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val amPm = if (hour < 12) "AM" else "PM"
        return String.format("%d:%02d %s", h12, minute, amPm)
    }
}
