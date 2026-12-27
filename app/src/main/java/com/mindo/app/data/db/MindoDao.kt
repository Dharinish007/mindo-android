package com.mindo.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MindoDao {

    @Query("SELECT * FROM app_configs")
    fun observeConfigs(): Flow<List<AppConfigEntity>>

    @Query("SELECT * FROM app_configs WHERE appId = :appId LIMIT 1")
    suspend fun getConfig(appId: String): AppConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConfig(config: AppConfigEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertConfigsIfAbsent(configs: List<AppConfigEntity>)

    @Query("SELECT * FROM daily_counts WHERE dayKey >= :sinceDayKey ORDER BY dayKey ASC")
    fun observeDailyCountsSince(sinceDayKey: String): Flow<List<DailyCountEntity>>

    @Query("SELECT * FROM daily_counts WHERE dayKey = :dayKey AND appId = :appId LIMIT 1")
    suspend fun getDailyCount(dayKey: String, appId: String): DailyCountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyCount(row: DailyCountEntity)

    @Query("DELETE FROM daily_counts WHERE dayKey = :dayKey")
    suspend fun clearDay(dayKey: String)

    @Query("SELECT * FROM watch_events WHERE dayKey = :dayKey")
    fun observeEventsForDay(dayKey: String): Flow<List<WatchEventEntity>>

    @Insert
    suspend fun insertEvent(event: WatchEventEntity)

    @Query("DELETE FROM watch_events WHERE dayKey = :dayKey")
    suspend fun clearEventsForDay(dayKey: String)
}
