package com.mindo.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.mindo.app.data.AppKey
import com.mindo.app.data.MoodState
import com.mindo.app.data.ThemeMode

@Immutable
data class MindoPalette(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceSoft: Color,
    val border: Color,
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    val track: Color,
    val btnDark: Color,
    val btnDarkFg: Color,
    val ytLong: Color,
    val ytLongSoft: Color,
    val ytLongInk: Color,
    val ytShorts: Color,
    val ytShortsSoft: Color,
    val ytShortsInk: Color,
    val instagram: Color,
    val instagramSoft: Color,
    val instagramInk: Color,
    val tiktok: Color,
    val tiktokSoft: Color,
    val tiktokInk: Color,
    val energyBg: Color,
    val energyInk: Color,
    val healthyBg: Color,
    val healthyInk: Color,
    val dullBg: Color,
    val dullInk: Color,
    val sadBg: Color,
    val sadInk: Color,
    val streakBg: Color,
    val streakInk: Color,
    val mint: Color,
) {
    fun appColor(key: AppKey): Color = when (key) {
        AppKey.YT_LONG -> ytLong
        AppKey.YT_SHORTS -> ytShorts
        AppKey.INSTAGRAM -> instagram
        AppKey.TIKTOK -> tiktok
    }

    fun moodBg(mood: MoodState): Color = when (mood) {
        MoodState.ENERGETIC -> energyBg
        MoodState.HEALTHY -> healthyBg
        MoodState.DULL -> dullBg
        MoodState.SAD -> sadBg
    }

    fun moodInk(mood: MoodState): Color = when (mood) {
        MoodState.ENERGETIC -> energyInk
        MoodState.HEALTHY -> healthyInk
        MoodState.DULL -> dullInk
        MoodState.SAD -> sadInk
    }

    fun brainCardBg(mood: MoodState): Color = when (mood) {
        MoodState.ENERGETIC -> Color(0xFFE8F5EE)
        MoodState.HEALTHY -> Color(0xFFE9F2FB)
        MoodState.DULL -> Color(0xFFEAEEF1)
        MoodState.SAD -> Color(0xFFEDEDF9)
    }
}

val LightMindoPalette = MindoPalette(
    isDark = false,
    bg = Color(0xFFF6F5F2),
    surface = Color(0xFFFFFFFF),
    surfaceSoft = Color(0xFFF0EEE9),
    border = Color(0x1214141C),
    ink = Color(0xFF15151B),
    ink2 = Color(0xFF666674),
    ink3 = Color(0xFF92929F),
    track = Color(0xFFEAE7E0),
    btnDark = Color(0xFF15151B),
    btnDarkFg = Color(0xFFFFFFFF),
    ytLong = Color(0xFFE52D27),
    ytLongSoft = Color(0xFFFDECEC),
    ytLongInk = Color(0xFFB81D18),
    ytShorts = Color(0xFFFF5E3A),
    ytShortsSoft = Color(0xFFFFF0EB),
    ytShortsInk = Color(0xFFC43A1A),
    instagram = Color(0xFFE1306C),
    instagramSoft = Color(0xFFFDEBF1),
    instagramInk = Color(0xFFB01E51),
    tiktok = Color(0xFF00B8C9),
    tiktokSoft = Color(0xFFE6F9FA),
    tiktokInk = Color(0xFF007480),
    energyBg = Color(0xFFE8F5EE),
    energyInk = Color(0xFF0A7B52),
    healthyBg = Color(0xFFE9F2FB),
    healthyInk = Color(0xFF1D5EA8),
    dullBg = Color(0xFFEAEEF1),
    dullInk = Color(0xFF4A5160),
    sadBg = Color(0xFFEDEDF9),
    sadInk = Color(0xFF4B4799),
    streakBg = Color(0xFFFFF4DF),
    streakInk = Color(0xFFA86400),
    mint = Color(0xFF10B981),
)

val DarkMindoPalette = MindoPalette(
    isDark = true,
    bg = Color(0xFF101015),
    surface = Color(0xFF1B1B23),
    surfaceSoft = Color(0xFF252530),
    border = Color(0x14FFFFFF),
    ink = Color(0xFFF6F6F9),
    ink2 = Color(0xFFA0A0AE),
    ink3 = Color(0xFF767685),
    track = Color(0xFF2B2B38),
    btnDark = Color(0xFFF6F6F9),
    btnDarkFg = Color(0xFF14141A),
    ytLong = Color(0xFFFF4742),
    ytLongSoft = Color(0xFF361918),
    ytLongInk = Color(0xFFFF9C98),
    ytShorts = Color(0xFFFF7A52),
    ytShortsSoft = Color(0xFF382018),
    ytShortsInk = Color(0xFFFFB59E),
    instagram = Color(0xFFF2558D),
    instagramSoft = Color(0xFF351926),
    instagramInk = Color(0xFFFFA8C8),
    tiktok = Color(0xFF25F4EE),
    tiktokSoft = Color(0xFF122D30),
    tiktokInk = Color(0xFF82F9F5),
    energyBg = Color(0xFF182722),
    energyInk = Color(0xFF6EE7B7),
    healthyBg = Color(0xFF172334),
    healthyInk = Color(0xFF93C5FD),
    dullBg = Color(0xFF22242C),
    dullInk = Color(0xFFCFD4DE),
    sadBg = Color(0xFF201F34),
    sadInk = Color(0xFFBBB7F5),
    streakBg = Color(0xFF332712),
    streakInk = Color(0xFFFFD175),
    mint = Color(0xFF10B981),
)

val LocalMindoPalette = staticCompositionLocalOf { LightMindoPalette }

@Composable
fun MindoTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit,
) {
    val palette = if (themeMode == ThemeMode.DARK) DarkMindoPalette else LightMindoPalette
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            background = palette.bg,
            surface = palette.surface,
            onBackground = palette.ink,
            onSurface = palette.ink,
            primary = palette.btnDark,
            onPrimary = palette.btnDarkFg,
        )
    } else {
        lightColorScheme(
            background = palette.bg,
            surface = palette.surface,
            onBackground = palette.ink,
            onSurface = palette.ink,
            primary = palette.btnDark,
            onPrimary = palette.btnDarkFg,
        )
    }

    CompositionLocalProvider(LocalMindoPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content,
        )
    }
}
