package com.mindo.app.data

enum class AppKey(
    val id: String,
    val displayName: String,
    val shortName: String,
    val defaultBreakAt: Int,
    val defaultLimit: Int,
    val avgMinutesPerVideo: Float,
) {
    YT_LONG("yt_long", "YouTube Long", "YT", 15, 20, 6.0f),
    YT_SHORTS("yt_shorts", "YouTube Shorts", "Shorts", 15, 25, 0.7f),
    INSTAGRAM("instagram", "Instagram", "IG", 15, 25, 0.7f),
    TIKTOK("tiktok", "TikTok", "TT", 15, 25, 0.7f);

    companion object {
        fun fromId(id: String): AppKey = entries.firstOrNull { it.id == id } ?: YT_LONG
    }
}

enum class AppStage {
    OFF_TODAY,
    HEALTHY,
    GRAYSCALE_BREAK,
    LOCKED,
}

enum class MoodState(val label: String) {
    ENERGETIC("Energetic"),
    HEALTHY("Healthy"),
    DULL("Dull · B&W"),
    SAD("Sad · Rest"),
}

enum class ThemeMode { LIGHT, DARK }

enum class LockMode { SOFT, HARD }

enum class GrayscaleStyle { TRUE_BW, DIM_VEIL }

enum class DashboardRange(val label: String) {
    DAY("Today"),
    WEEK("7D"),
    MONTH("30D"),
}

data class AppRuleState(
    val key: AppKey,
    val countToday: Int,
    val breakAt: Int,
    val baseLimit: Int,
    val extraGrantedToday: Int,
    val offToday: Boolean,
    val streakDays: Int,
) {
    val effectiveLimit: Int get() = (baseLimit + extraGrantedToday).coerceAtLeast(1)
    val stage: AppStage
        get() = when {
            offToday -> AppStage.OFF_TODAY
            countToday >= effectiveLimit -> AppStage.LOCKED
            countToday >= breakAt -> AppStage.GRAYSCALE_BREAK
            else -> AppStage.HEALTHY
        }
}

data class StackedBarPoint(
    val label: String,
    val counts: Map<AppKey, Int>,
) {
    val total: Int get() = counts.values.sum()
}

data class MindoSettings(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val lockMode: LockMode = LockMode.SOFT,
    val grayscaleStyle: GrayscaleStyle = GrayscaleStyle.TRUE_BW,
    val lockNote: String = "Give your brain a rest.",
    val softCountdownSeconds: Int = 10,
    val softExtraVideos: Int = 5,
    val resetHour: Int = 0, // 0 = 12:00 AM, 4 = 4:00 AM
    val debounceMillis: Long = 3_000L,
)

data class MindoDashboardState(
    val apps: List<AppRuleState>,
    val overallMood: MoodState,
    val settings: MindoSettings,
    val todayDayKey: String,
    val activeCountToday: Int,
    val activeLimitToday: Int,
    val estimatedMinutesSavedToday: Int,
    val bestStreakDays: Int,
    val dayBars: List<StackedBarPoint>,
    val weekBars: List<StackedBarPoint>,
    val monthBars: List<StackedBarPoint>,
)
