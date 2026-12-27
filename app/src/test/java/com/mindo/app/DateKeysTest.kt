package com.mindo.app

import com.mindo.app.domain.DateKeys
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class DateKeysTest {

    @Test
    fun `custom reset hour rolls over at 4am instead of midnight`() {
        val zone = ZoneId.of("UTC")
        val at2am = LocalDateTime.of(2026, 12, 27, 2, 15).atZone(zone).toInstant().toEpochMilli()
        val at5am = LocalDateTime.of(2026, 12, 27, 5, 0).atZone(zone).toInstant().toEpochMilli()

        assertEquals("2026-12-26", DateKeys.currentDayKey(at2am, resetHour = 4, zoneId = zone))
        assertEquals("2026-12-27", DateKeys.currentDayKey(at5am, resetHour = 4, zoneId = zone))
        assertEquals("2026-12-27", DateKeys.currentDayKey(at2am, resetHour = 0, zoneId = zone))
    }

    @Test
    fun `recent day keys return ascending order ending on today`() {
        val keys = DateKeys.recentDayKeys("2026-12-27", 3)
        assertEquals(listOf("2026-12-25", "2026-12-26", "2026-12-27"), keys)
    }
}
