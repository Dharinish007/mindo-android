package com.mindo.app

import com.mindo.app.data.AppKey
import com.mindo.app.data.AppRuleState
import com.mindo.app.data.AppStage
import com.mindo.app.data.MoodState
import com.mindo.app.domain.CountingEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CountingEngineTest {

    @Test
    fun `debounce prevents instant double count and counts after dwell`() {
        val engine = CountingEngine()
        // First sight starts dwell timer -> must NOT count yet
        assertFalse(engine.shouldCountVideo(AppKey.YT_SHORTS, "sig_1", nowMs = 1_000L, debounceMs = 3_000L))
        // After 1.5s still too soon
        assertFalse(engine.shouldCountVideo(AppKey.YT_SHORTS, "sig_1", nowMs = 2_500L, debounceMs = 3_000L))
        // After 3.1s genuine watch -> COUNT!
        assertTrue(engine.shouldCountVideo(AppKey.YT_SHORTS, "sig_1", nowMs = 4_100L, debounceMs = 3_000L))
        // Same video resumed/paused later -> must NOT double-count
        assertFalse(engine.shouldCountVideo(AppKey.YT_SHORTS, "sig_1", nowMs = 12_000L, debounceMs = 3_000L))
    }

    @Test
    fun `youtube long and shorts maintain completely separate sessions`() {
        val engine = CountingEngine()
        assertTrue(engine.shouldCountVideo(AppKey.YT_LONG, "video_a", nowMs = 1_000L, debounceMs = 0L))
        // Same signature string on Shorts counts independently
        assertTrue(engine.shouldCountVideo(AppKey.YT_SHORTS, "video_a", nowMs = 1_100L, debounceMs = 0L))
    }

    @Test
    fun `two stage break and final limit stages transition accurately`() {
        val healthy = AppRuleState(AppKey.YT_LONG, countToday = 10, breakAt = 15, baseLimit = 20, extraGrantedToday = 0, offToday = false, streakDays = 3)
        assertEquals(AppStage.HEALTHY, healthy.stage)

        val grayBreak = healthy.copy(countToday = 15)
        assertEquals(AppStage.GRAYSCALE_BREAK, grayBreak.stage)

        val locked = healthy.copy(countToday = 20)
        assertEquals(AppStage.LOCKED, locked.stage)

        // Granting +5 from Soft Lock moves it back to Grayscale Break (not locked)
        val granted = locked.copy(extraGrantedToday = 5)
        assertEquals(25, granted.effectiveLimit)
        assertEquals(AppStage.GRAYSCALE_BREAK, granted.stage)

        // Turning Off Today overrides lock & grayscale cleanly
        val paused = locked.copy(offToday = true)
        assertEquals(AppStage.OFF_TODAY, paused.stage)
    }

    @Test
    fun `overall brain mood reflects energetic healthy dull and sad states`() {
        val energetic = listOf(
            AppRuleState(AppKey.YT_LONG, 4, 15, 20, 0, false, 3),
            AppRuleState(AppKey.INSTAGRAM, 5, 15, 25, 0, false, 5),
        )
        assertEquals(MoodState.ENERGETIC, CountingEngine.computeOverallMood(energetic))

        val healthy = listOf(
            AppRuleState(AppKey.YT_LONG, 12, 15, 20, 0, false, 3),
            AppRuleState(AppKey.INSTAGRAM, 12, 15, 25, 0, false, 5),
        )
        assertEquals(MoodState.HEALTHY, CountingEngine.computeOverallMood(healthy))

        val dull = listOf(
            AppRuleState(AppKey.YT_LONG, 16, 15, 20, 0, false, 3),
            AppRuleState(AppKey.INSTAGRAM, 4, 15, 25, 0, false, 5),
        )
        assertEquals(MoodState.DULL, CountingEngine.computeOverallMood(dull))

        val sad = listOf(
            AppRuleState(AppKey.YT_LONG, 20, 15, 20, 0, false, 3),
            AppRuleState(AppKey.INSTAGRAM, 4, 15, 25, 0, false, 5),
        )
        assertEquals(MoodState.SAD, CountingEngine.computeOverallMood(sad))

        // Locked app paused for today no longer makes brain sad
        val pausedLocked = listOf(
            AppRuleState(AppKey.YT_LONG, 20, 15, 20, 0, offToday = true, streakDays = 3),
            AppRuleState(AppKey.INSTAGRAM, 4, 15, 25, 0, false, 5),
        )
        assertEquals(MoodState.ENERGETIC, CountingEngine.computeOverallMood(pausedLocked))
    }

    @Test
    fun `independent streak preserves paused days and stops on over-limit days`() {
        val history = mapOf(
            "2026-12-26" to 18,
            // 2026-12-25 paused -> should NOT break streak!
            "2026-12-24" to 15,
            "2026-12-23" to 25, // over limit 20 -> stops streak
        )
        val paused = setOf("2026-12-25")
        val streak = CountingEngine.computeStreak(
            todayDayKey = "2026-12-27",
            todayCount = 10,
            todayLimit = 20,
            todayOff = false,
            historyByDay = history,
            pausedDays = paused,
        )
        // Dec 24 + Dec 26 + Today (Dec 27) = 3 days
        assertEquals(3, streak)
    }

    @Test
    fun `estimated minutes saved ignores paused apps`() {
        val apps = listOf(
            AppRuleState(AppKey.YT_LONG, countToday = 10, breakAt = 15, baseLimit = 20, extraGrantedToday = 0, offToday = false, streakDays = 2), // 10 * 6 = 60m
            AppRuleState(AppKey.INSTAGRAM, countToday = 0, breakAt = 15, baseLimit = 25, extraGrantedToday = 0, offToday = true, streakDays = 4), // ignored
        )
        assertEquals(60, CountingEngine.estimatedMinutesSaved(apps))
    }
}
