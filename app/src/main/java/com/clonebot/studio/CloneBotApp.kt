package com.clonebot.studio
import android.app.Application
import com.clonebot.studio.data.CloneRepository
class CloneBotApp : Application() {
    val cloneRepository: CloneRepository by lazy {
        CloneRepository(this)
    }
    override fun onCreate() {
        super.onCreate()
        instance = this
    }
    companion object {
        lateinit var instance: CloneBotApp
            private set
    }
}