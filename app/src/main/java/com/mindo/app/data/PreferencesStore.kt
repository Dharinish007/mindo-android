package com.mindo.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.mindoDataStore: DataStore<Preferences> by preferencesDataStore(name = "mindo_prefs")

class PreferencesStore(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LOCK_MODE = stringPreferencesKey("lock_mode")
        val GRAYSCALE_STYLE = stringPreferencesKey("grayscale_style")
        val LOCK_NOTE = stringPreferencesKey("lock_note")
        val SOFT_COUNTDOWN = intPreferencesKey("soft_countdown")
        val SOFT_EXTRA = intPreferencesKey("soft_extra")
        val RESET_HOUR = intPreferencesKey("reset_hour")
        val DEBOUNCE_MS = longPreferencesKey("debounce_ms")
    }

    val settingsFlow: Flow<MindoSettings> = context.mindoDataStore.data.map { p ->
        MindoSettings(
            themeMode = runCatching { ThemeMode.valueOf(p[Keys.THEME_MODE] ?: "LIGHT") }.getOrDefault(ThemeMode.LIGHT),
            lockMode = runCatching { LockMode.valueOf(p[Keys.LOCK_MODE] ?: "SOFT") }.getOrDefault(LockMode.SOFT),
            grayscaleStyle = runCatching { GrayscaleStyle.valueOf(p[Keys.GRAYSCALE_STYLE] ?: "TRUE_BW") }.getOrDefault(GrayscaleStyle.TRUE_BW),
            lockNote = p[Keys.LOCK_NOTE] ?: "Give your brain a rest.",
            softCountdownSeconds = p[Keys.SOFT_COUNTDOWN] ?: 10,
            softExtraVideos = p[Keys.SOFT_EXTRA] ?: 5,
            resetHour = p[Keys.RESET_HOUR] ?: 0,
            debounceMillis = p[Keys.DEBOUNCE_MS] ?: 3_000L,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.mindoDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLockMode(mode: LockMode) {
        context.mindoDataStore.edit { it[Keys.LOCK_MODE] = mode.name }
    }

    suspend fun setGrayscaleStyle(style: GrayscaleStyle) {
        context.mindoDataStore.edit { it[Keys.GRAYSCALE_STYLE] = style.name }
    }

    suspend fun setLockNote(note: String) {
        context.mindoDataStore.edit { it[Keys.LOCK_NOTE] = note.take(64) }
    }
}
