package com.mindo.app.data

import com.mindo.app.data.db.AppConfigEntity
import com.mindo.app.data.db.DailyCountEntity
import com.mindo.app.data.db.MindoDatabase
import com.mindo.app.data.db.WatchEventEntity
import com.mindo.app.domain.CountingEngine
import com.mindo.app.domain.DateKeys
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant
import java.time.ZoneId

class MindoRepository(
    private val db: MindoDatabase,
    private val prefs: PreferencesStore,
) {
    private val dao = db.dao()
    private val writeMutex = Mutex()

    suspend fun initialize() {
        MindoDatabase.ensureDefaults(db)
    }

    fun observeSettings(): Flow<MindoSettings> = prefs.settingsFlow

    fun observeDashboard(): Flow<MindoDashboardState> {
        val todayKey = DateKeys.currentDayKey(resetHour = 0)
        val since30 = DateKeys.previousDayKey(todayKey, 35)

        return combine(
            dao.observeConfigs(),
            dao.observeDailyCountsSince(since30),
            dao.observeEventsForDay(todayKey),
            prefs.settingsFlow,
        ) { configs, counts, todayEvents, settings ->
            val effectiveToday = DateKeys.currentDayKey(resetHour = settings.resetHour)
            val cfgMap = configs.associateBy { it.appId }

            val countsByDayAndApp = counts.groupBy { it.dayKey }
                .mapValues { (_, list) -> list.associateBy { it.appId } }

            val apps = AppKey.entries.map { key ->
                val cfg = cfgMap[key.id] ?: AppConfigEntity(key.id, key.defaultBreakAt, key.defaultLimit, null)
                val todayRow = countsByDayAndApp[effectiveToday]?.get(key.id)
                val offToday = cfg.pausedDayKey == effectiveToday
                val historyCounts = mutableMapOf<String, Int>()
                val pausedDays = mutableSetOf<String>()
                counts.filter { it.appId == key.id && it.dayKey != effectiveToday }.forEach { row ->
                    if (row.wasPaused) pausedDays.add(row.dayKey)
                    else historyCounts[row.dayKey] = row.count
                }
                val streak = CountingEngine.computeStreak(
                    todayDayKey = effectiveToday,
                    todayCount = todayRow?.count ?: 0,
                    todayLimit = cfg.dailyLimit + (todayRow?.extraGranted ?: 0),
                    todayOff = offToday,
                    historyByDay = historyCounts,
                    pausedDays = pausedDays,
                )
                AppRuleState(
                    key = key,
                    countToday = todayRow?.count ?: 0,
                    breakAt = cfg.breakAt.coerceIn(1, cfg.dailyLimit.coerceAtLeast(1)),
                    baseLimit = cfg.dailyLimit.coerceAtLeast(1),
                    extraGrantedToday = todayRow?.extraGranted ?: 0,
                    offToday = offToday,
                    streakDays = streak,
                )
            }

            val activeApps = apps.filterNot { it.offToday }
            val dayBars = buildTodayHourlyBars(todayEvents)
            val weekBars = buildRecentDayBars(effectiveToday, countsByDayAndApp, 7)
            val monthBars = buildWeeklyBars(effectiveToday, countsByDayAndApp)

            MindoDashboardState(
                apps = apps,
                overallMood = CountingEngine.computeOverallMood(apps),
                settings = settings,
                todayDayKey = effectiveToday,
                activeCountToday = activeApps.sumOf { it.countToday },
                activeLimitToday = activeApps.sumOf { it.effectiveLimit },
                estimatedMinutesSavedToday = CountingEngine.estimatedMinutesSaved(apps),
                bestStreakDays = apps.maxOfOrNull { it.streakDays } ?: 0,
                dayBars = dayBars,
                weekBars = weekBars,
                monthBars = monthBars,
            )
        }
    }

    suspend fun getAppRuleState(key: AppKey): AppRuleState = writeMutex.withLock {
        val settings = prefs.settingsFlow.first()
        val today = DateKeys.currentDayKey(resetHour = settings.resetHour)
        val cfg = dao.getConfig(key.id) ?: AppConfigEntity(key.id, key.defaultBreakAt, key.defaultLimit, null)
        val row = dao.getDailyCount(today, key.id)
        AppRuleState(
            key = key,
            countToday = row?.count ?: 0,
            breakAt = cfg.breakAt.coerceIn(1, cfg.dailyLimit.coerceAtLeast(1)),
            baseLimit = cfg.dailyLimit.coerceAtLeast(1),
            extraGrantedToday = row?.extraGranted ?: 0,
            offToday = cfg.pausedDayKey == today,
            streakDays = 0,
        )
    }

    suspend fun incrementCount(key: AppKey): AppRuleState = writeMutex.withLock {
        val settings = prefs.settingsFlow.first()
        val now = System.currentTimeMillis()
        val today = DateKeys.currentDayKey(epochMillis = now, resetHour = settings.resetHour)
        val hour = Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).hour

        val cfg = dao.getConfig(key.id) ?: AppConfigEntity(key.id, key.defaultBreakAt, key.defaultLimit, null)
        if (cfg.pausedDayKey == today) {
            return@withLock AppRuleState(key, dao.getDailyCount(today, key.id)?.count ?: 0, cfg.breakAt, cfg.dailyLimit, 0, true, 0)
        }

        val current = dao.getDailyCount(today, key.id)
        val nextCount = (current?.count ?: 0) + 1
        dao.upsertDailyCount(
            DailyCountEntity(
                dayKey = today,
                appId = key.id,
                count = nextCount,
                extraGranted = current?.extraGranted ?: 0,
                wasPaused = false,
            )
        )
        dao.insertEvent(
            WatchEventEntity(
                dayKey = today,
                hourOfDay = hour,
                appId = key.id,
                timestampMs = now,
            )
        )
        AppRuleState(
            key = key,
            countToday = nextCount,
            breakAt = cfg.breakAt.coerceIn(1, cfg.dailyLimit.coerceAtLeast(1)),
            baseLimit = cfg.dailyLimit.coerceAtLeast(1),
            extraGrantedToday = current?.extraGranted ?: 0,
            offToday = false,
            streakDays = 0,
        )
    }

    suspend fun grantExtraVideos(key: AppKey, extra: Int) = writeMutex.withLock {
        val settings = prefs.settingsFlow.first()
        val today = DateKeys.currentDayKey(resetHour = settings.resetHour)
        val current = dao.getDailyCount(today, key.id)
        dao.upsertDailyCount(
            DailyCountEntity(
                dayKey = today,
                appId = key.id,
                count = current?.count ?: 0,
                extraGranted = (current?.extraGranted ?: 0) + extra.coerceAtLeast(1),
                wasPaused = current?.wasPaused ?: false,
            )
        )
    }

    suspend fun updateLimits(key: AppKey, breakAt: Int, dailyLimit: Int) = writeMutex.withLock {
        val safeLimit = dailyLimit.coerceIn(1, 500)
        val safeBreak = breakAt.coerceIn(1, safeLimit)
        val current = dao.getConfig(key.id) ?: AppConfigEntity(key.id, key.defaultBreakAt, key.defaultLimit, null)
        dao.upsertConfig(current.copy(breakAt = safeBreak, dailyLimit = safeLimit))
    }

    suspend fun setOffToday(key: AppKey, offToday: Boolean) = writeMutex.withLock {
        val settings = prefs.settingsFlow.first()
        val today = DateKeys.currentDayKey(resetHour = settings.resetHour)
        val current = dao.getConfig(key.id) ?: AppConfigEntity(key.id, key.defaultBreakAt, key.defaultLimit, null)
        dao.upsertConfig(current.copy(pausedDayKey = if (offToday) today else null))

        val dayRow = dao.getDailyCount(today, key.id)
        dao.upsertDailyCount(
            DailyCountEntity(
                dayKey = today,
                appId = key.id,
                count = dayRow?.count ?: 0,
                extraGranted = dayRow?.extraGranted ?: 0,
                wasPaused = offToday,
            )
        )
    }

    suspend fun resetToday() = writeMutex.withLock {
        val settings = prefs.settingsFlow.first()
        val today = DateKeys.currentDayKey(resetHour = settings.resetHour)
        dao.clearDay(today)
        dao.clearEventsForDay(today)
        AppKey.entries.forEach { key ->
            val cfg = dao.getConfig(key.id)
            if (cfg != null && cfg.pausedDayKey == today) {
                dao.upsertConfig(cfg.copy(pausedDayKey = null))
            }
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) = prefs.setThemeMode(mode)
    suspend fun setLockMode(mode: LockMode) = prefs.setLockMode(mode)
    suspend fun setGrayscaleStyle(style: GrayscaleStyle) = prefs.setGrayscaleStyle(style)
    suspend fun setLockNote(note: String) = prefs.setLockNote(note)

    private fun buildTodayHourlyBars(events: List<WatchEventEntity>): List<StackedBarPoint> {
        val buckets = listOf(
            "9a" to 0..10,
            "12p" to 11..14,
            "3p" to 15..18,
            "Now" to 19..23,
        )
        return buckets.map { (label, range) ->
            val subset = events.filter { it.hourOfDay in range }
            val counts = AppKey.entries.associateWith { key -> subset.count { it.appId == key.id } }
            StackedBarPoint(label = label, counts = counts)
        }
    }

    private fun buildRecentDayBars(
        todayDayKey: String,
        byDay: Map<String, Map<String, DailyCountEntity>>,
        days: Int,
    ): List<StackedBarPoint> {
        return DateKeys.recentDayKeys(todayDayKey, days).map { key ->
            val label = if (key == todayDayKey) "Now" else DateKeys.shortWeekdayLabel(key)
            val rows = byDay[key].orEmpty()
            val counts = AppKey.entries.associateWith { app -> rows[app.id]?.count ?: 0 }
            StackedBarPoint(label = label, counts = counts)
        }
    }

    private fun buildWeeklyBars(
        todayDayKey: String,
        byDay: Map<String, Map<String, DailyCountEntity>>,
    ): List<StackedBarPoint> {
        val all28 = DateKeys.recentDayKeys(todayDayKey, 28)
        return all28.chunked(7).mapIndexed { index, weekKeys ->
            val counts = AppKey.entries.associateWith { app ->
                weekKeys.sumOf { dKey -> byDay[dKey]?.get(app.id)?.count ?: 0 }
            }
            StackedBarPoint(label = "W${index + 1}", counts = counts)
        }
    }
}
