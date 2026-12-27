package com.example

import android.app.Application
import com.example.data.db.AppDatabase
import com.example.data.db.SampleDataSeeder
import com.example.data.prefs.SettingsRepository
import com.example.data.repository.DocRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
    val database: AppDatabase by lazy { AppDatabase.getInstance(application) }
    val repository: DocRepository by lazy { DocRepository(application, database) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(application) }
}

class DocScannerApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            SampleDataSeeder.seedIfEmpty(this@DocScannerApp, container.database)
        }
    }
}
