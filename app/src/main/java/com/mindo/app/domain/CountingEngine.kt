package com.mindo.app.domain

import com.mindo.app.data.AppKey
import com.mindo.app.data.AppRuleState
import com.mindo.app.data.AppStage
import com.mindo.app.data.MoodState

/**
 * Pure Kotlin decision & counting engine (zero Android framework dependencies).
 * Handles:
 *  - Duplicate/micro-scroll debounce per app
 *  - Two-stage Grayscale Break & Final Limit evaluation
 *  - Per-app Off-Today bypass
 *  - Overall Brain mood derivation
 *  - Independent per-app streak calculation
 */
class CountingEngine {

    private data class SessionState(
        var lastSignature: String = "",
        var lastCountedAtMs: Long = 0L,
        var pendingSignature: String = "",
        var pendingSinceMs: Long = 0L,
    )

    private val sessions = mutableMapOf<AppKey, SessionState>()

    /**
     * Returns true ONLY when a genuine new video/Reel/Short should be counted.
     *
     * Rules:
     * 1. Empty signatures are ignored.
     * 2. Same signature as the last counted item is never double-counted (pause/resume safe).
     * 3. Requires staying on the new signature for at least [debounceMs] when > 0
     *    OR if immediate mode (debounceMs == 0), counts right away.
     * 4. Prevents rapid scroll bounces shorter than [minGapMs].
     */
    fun shouldCountVideo(
        appKey: AppKey,
        signature: String,
        nowMs: Long,
        debounceMs: Long,
        minGapMs: Long = 1_200L,
    ): Boolean {
        val cleanSig = signature.trim()
        if (cleanSig.isEmpty()) return false

        val session = sessions.getOrPut(appKey) { SessionState() }

        // Already counted this exact video
        if (cleanSig == session.lastSignature) return false

        // Track dwell start when signature changes
        if (cleanSig != session.pendingSignature) {
            session.pendingSignature = cleanSig
            session.pendingSinceMs = nowMs
            if (debounceMs > 0L) return false
        }

        // Verify dwell duration
        val dwelledMs = nowMs - session.pendingSinceMs
        if (debounceMs > 0L && dwelledMs < debounceMs) return false

        // Verify minimum gap between two counts
        if (session.lastCountedAtMs > 0L && (nowMs - session.lastCountedAtMs) < minGapMs) {
            return false
        }

        session.lastSignature = cleanSig
        session.lastCountedAtMs = nowMs
        return true
    }

    fun clearSession(appKey: AppKey) {
        sessions.remove(appKey)
    }

    fun clearAllSessions() {
        sessions.clear()
    }

    companion object {
        fun computeOverallMood(apps: List<AppRuleState>): MoodState {
            val active = apps.filterNot { it.offToday }
            if (active.isEmpty()) return MoodState.HEALTHY
            if (active.any { it.stage == AppStage.LOCKED }) return MoodState.SAD
            if (active.any { it.stage == AppStage.GRAYSCALE_BREAK }) return MoodState.DULL

            val totalWatched = active.sumOf { it.countToday }
            val totalLimit = active.sumOf { it.effectiveLimit }.coerceAtLeast(1)
            val ratio = totalWatched.toFloat() / totalLimit.toFloat()

            return if (ratio <= 0.45f) MoodState.ENERGETIC else MoodState.HEALTHY
        }

        /**
         * Independent streak calculator for ONE app.
         * Walks backward from yesterday (plus includes today if already active & under limit).
         * Days where the app was explicitly paused ("Off Today") do NOT break the streak.
         */
        fun computeStreak(
            todayDayKey: String,
            todayCount: Int,
            todayLimit: Int,
            todayOff: Boolean,
            historyByDay: Map<String, Int>,
            pausedDays: Set<String> = emptySet(),
            maxLookbackDays: Int = 365,
        ): Int {
            var streak = 0

            // Count past consecutive days within limit
            for (daysAgo in 1L..maxLookbackDays.toLong()) {
                val key = DateKeys.previousDayKey(todayDayKey, daysAgo)
                if (pausedDays.contains(key)) {
                    // Paused days preserve the streak without inflating it
                    continue
                }
                val dayCount = historyByDay[key] ?: break
                if (dayCount <= todayLimit) {
                    streak += 1
                } else {
                    break
                }
            }

            // Include today when the app is active and currently within limit
            if (!todayOff && todayCount <= todayLimit) {
                streak += 1
            }

            return streak
        }

        fun estimatedMinutesSaved(apps: List<AppRuleState>): Int {
            return apps
                .filterNot { it.offToday }
                .sumOf { app ->
                    val remaining = (app.effectiveLimit - app.countToday).coerceAtLeast(0)
                    (remaining * app.key.avgMinutesPerVideo).toDouble()
                }
                .toInt()
                .coerceAtLeast(0)
        }
    }
}
