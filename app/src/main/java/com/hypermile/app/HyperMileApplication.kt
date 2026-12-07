package com.hypermile.app

import android.app.Application
import com.hypermile.app.data.backup.BackupManager
import com.hypermile.app.data.local.HyperMileDatabase
import com.hypermile.app.data.preferences.SettingsStore
import com.hypermile.app.data.repository.HyperMileRepository
import com.hypermile.app.reminder.NotificationHelper

class HyperMileApplication : Application() {
    lateinit var database: HyperMileDatabase
        private set
    lateinit var settingsStore: SettingsStore
        private set
    lateinit var repository: HyperMileRepository
        private set
    lateinit var backupManager: BackupManager
        private set

    override fun onCreate() {
        super.onCreate()
        database = HyperMileDatabase.getInstance(this)
        settingsStore = SettingsStore(this)
        repository = HyperMileRepository(database, settingsStore)
        backupManager = BackupManager(this, repository)
        NotificationHelper.ensureChannel(this)
    }
}
