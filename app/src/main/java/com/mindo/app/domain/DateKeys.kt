package com.mindo.app.domain

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Day-key helper supporting optional late-night reset hours (e.g., 00:00 or 04:00).
 * Always formats consistently as ISO yyyy-MM-dd for clean SQLite sorting.
 */
object DateKeys {
    private val FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun currentDayKey(
        epochMillis: Long = System.currentTimeMillis(),
        resetHour: Int = 0,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): String {
        val zdt = Instant.ofEpochMilli(epochMillis).atZone(zoneId)
        val effectiveDate = if (resetHour in 1..12 && zdt.hour < resetHour) {
            zdt.toLocalDate().minusDays(1)
        } else {
            zdt.toLocalDate()
        }
        return effectiveDate.format(FORMATTER)
    }

    fun parse(dayKey: String): LocalDate = LocalDate.parse(dayKey, FORMATTER)

    fun previousDayKey(dayKey: String, daysAgo: Long = 1): String =
        parse(dayKey).minusDays(daysAgo).format(FORMATTER)

    fun recentDayKeys(todayDayKey: String, count: Int): List<String> {
        val today = parse(todayDayKey)
        return (count - 1 downTo 0).map { offset ->
            today.minusDays(offset.toLong()).format(FORMATTER)
        }
    }

    fun shortWeekdayLabel(dayKey: String): String {
        val date = parse(dayKey)
        return date.dayOfWeek.name.first().toString()
    }
}
