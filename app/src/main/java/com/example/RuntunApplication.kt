package com.example

import android.app.Application
import com.example.data.PreferencesRepository
import com.example.data.RuntunDatabase
import com.example.data.RuntunRepository
import com.example.notifications.NotificationHelper

class AppContainer(application: Application) {
    private val database: RuntunDatabase = RuntunDatabase.getInstance(application)
    val preferences: PreferencesRepository = PreferencesRepository(application)
    val repository: RuntunRepository = RuntunRepository(
        dao = database.runtunDao(),
        preferences = preferences
    )
}

class RuntunApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.ensureChannels(this)
    }
}
