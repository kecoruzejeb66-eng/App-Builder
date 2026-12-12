package com.hash3.physicsai

import android.app.Application
import com.hash3.physicsai.data.AppDatabase
import com.hash3.physicsai.data.SettingsDataStore

class PhysicsAiApp : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val settingsStore by lazy { SettingsDataStore(this) }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: PhysicsAiApp
            private set
    }
}