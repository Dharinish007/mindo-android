package com.mindo.app

import android.app.Application
import com.mindo.app.data.MindoRepository
import com.mindo.app.data.PreferencesStore
import com.mindo.app.data.db.MindoDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MindoApp : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var repository: MindoRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val database = MindoDatabase.getInstance(this)
        val prefs = PreferencesStore(this)
        repository = MindoRepository(database, prefs)
        appScope.launch {
            repository.initialize()
        }
    }
}
