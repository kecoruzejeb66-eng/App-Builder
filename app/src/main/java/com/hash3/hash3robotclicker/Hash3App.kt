package com.hash3.hash3robotclicker

import android.app.Application
import android.content.Context
import android.content.SharedPreferences

class Hash3App : Application() {
    companion object {
        lateinit var instance: Hash3App
            private set
        lateinit var prefs: SharedPreferences
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        prefs = getSharedPreferences("hash3_robot_prefs", Context.MODE_PRIVATE)
    }
}