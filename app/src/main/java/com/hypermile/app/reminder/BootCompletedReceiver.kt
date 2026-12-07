package com.hypermile.app.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.hypermile.app.data.preferences.SettingsStore

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            val settings = SettingsStore(context.applicationContext).current
            ReminderScheduler.syncSchedule(context.applicationContext, settings)
        }
    }
}
