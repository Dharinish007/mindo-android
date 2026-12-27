package com.mindo.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Per-app rules configured by the user (break threshold, daily cap, and Off-Today pause key).
 */
@Entity(tableName = "app_configs")
data class AppConfigEntity(
    @PrimaryKey val appId: String,
    val breakAt: Int,
    val dailyLimit: Int,
    /** If equal to current dayKey, tracking/grayscale/lock are paused for this app today only. */
    val pausedDayKey: String? = null,
)

/**
 * Daily aggregate count per app, plus optional Soft Lock extra grants & paused flag.
 */
@Entity(tableName = "daily_counts", primaryKeys = ["dayKey", "appId"])
data class DailyCountEntity(
    val dayKey: String,
    val appId: String,
    val count: Int,
    val extraGranted: Int = 0,
    val wasPaused: Boolean = false,
)

/**
 * Lightweight hourly timestamp bucket (never stores video titles — 100% private).
 */
@Entity(tableName = "watch_events")
data class WatchEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayKey: String,
    val hourOfDay: Int,
    val appId: String,
    val timestampMs: Long,
)
