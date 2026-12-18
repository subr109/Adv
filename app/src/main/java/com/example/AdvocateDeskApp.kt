package com.example

import android.app.Application
import com.example.data.local.AdvocateDatabase
import com.example.data.preferences.ChamberPreferences
import com.example.data.repository.AdvocateRepository
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AdvocateDeskApp : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AdvocateDatabase by lazy { AdvocateDatabase.getInstance(this) }
    val preferences: ChamberPreferences by lazy { ChamberPreferences(this) }
    val repository: AdvocateRepository by lazy { AdvocateRepository(this, database) }

    override fun onCreate() {
        super.onCreate()
        ReminderScheduler.ensureNotificationChannel(this)
        appScope.launch {
            preferences.clearDemoSessionIfPresent()
        }
    }
}
