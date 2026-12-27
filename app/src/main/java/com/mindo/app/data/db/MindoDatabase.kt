package com.mindo.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.mindo.app.data.AppKey

@Database(
    entities = [AppConfigEntity::class, DailyCountEntity::class, WatchEventEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class MindoDatabase : RoomDatabase() {
    abstract fun dao(): MindoDao

    companion object {
        @Volatile
        private var INSTANCE: MindoDatabase? = null

        fun getInstance(context: Context): MindoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MindoDatabase::class.java,
                    "mindo.db",
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }

        suspend fun ensureDefaults(db: MindoDatabase) {
            val defaults = AppKey.entries.map { key ->
                AppConfigEntity(
                    appId = key.id,
                    breakAt = key.defaultBreakAt,
                    dailyLimit = key.defaultLimit,
                    pausedDayKey = null,
                )
            }
            db.dao().insertConfigsIfAbsent(defaults)
        }
    }
}
