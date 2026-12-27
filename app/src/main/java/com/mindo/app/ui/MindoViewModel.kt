package com.mindo.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindo.app.MindoApp
import com.mindo.app.data.AppKey
import com.mindo.app.data.GrayscaleStyle
import com.mindo.app.data.LockMode
import com.mindo.app.data.MindoDashboardState
import com.mindo.app.data.MindoSettings
import com.mindo.app.data.MoodState
import com.mindo.app.data.ThemeMode
import com.mindo.app.domain.DateKeys
import com.mindo.app.service.PermissionHelper
import com.mindo.app.service.PermissionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MindoViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as MindoApp).repository

    val dashboard: StateFlow<MindoDashboardState> = repo.observeDashboard()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MindoDashboardState(
                apps = emptyList(),
                overallMood = MoodState.ENERGETIC,
                settings = MindoSettings(),
                todayDayKey = DateKeys.currentDayKey(),
                activeCountToday = 0,
                activeLimitToday = 95,
                estimatedMinutesSavedToday = 0,
                bestStreakDays = 0,
                dayBars = emptyList(),
                weekBars = emptyList(),
                monthBars = emptyList(),
            ),
        )

    private val _permissions = MutableStateFlow(PermissionHelper.snapshot(application))
    val permissions: StateFlow<PermissionStatus> = _permissions.asStateFlow()

    fun refreshPermissions() {
        _permissions.value = PermissionHelper.snapshot(getApplication())
    }

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { repo.setThemeMode(mode) }
    fun setLockMode(mode: LockMode) = viewModelScope.launch { repo.setLockMode(mode) }
    fun setGrayscaleStyle(style: GrayscaleStyle) = viewModelScope.launch { repo.setGrayscaleStyle(style) }
    fun setLockNote(note: String) = viewModelScope.launch { repo.setLockNote(note) }

    fun updateLimits(key: AppKey, breakAt: Int, limit: Int) = viewModelScope.launch {
        repo.updateLimits(key, breakAt, limit)
    }

    fun setOffToday(key: AppKey, offToday: Boolean) = viewModelScope.launch {
        repo.setOffToday(key, offToday)
    }

    fun simulateIncrement(key: AppKey) = viewModelScope.launch {
        repo.incrementCount(key)
    }

    fun grantExtra(key: AppKey, extra: Int) = viewModelScope.launch {
        repo.grantExtraVideos(key, extra)
    }

    fun resetToday() = viewModelScope.launch {
        repo.resetToday()
    }
}
