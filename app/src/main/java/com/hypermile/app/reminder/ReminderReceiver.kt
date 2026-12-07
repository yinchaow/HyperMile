package com.hypermile.app.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.hypermile.app.data.local.HyperMileDatabase
import com.hypermile.app.data.preferences.SettingsStore
import com.hypermile.app.domain.FullChargeReminderCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settingsStore = SettingsStore(appContext)
                val settings = settingsStore.current
                if (!settings.reminderEnabled) return@launch

                val db = HyperMileDatabase.getInstance(appContext)
                val vehicle = db.vehicleDao().getById(settings.activeVehicleId)
                    ?: db.vehicleDao().getAll().firstOrNull()

                if (vehicle != null) {
                    val lastFullDay = db.recordDao().getLatestFullChargeEpochDay(vehicle.id)
                    val todayEpochDay = LocalDate.now().toEpochDay()
                    val status = FullChargeReminderCalculator.evaluate(
                        lastFullChargeEpochDay = lastFullDay,
                        todayEpochDay = todayEpochDay,
                        warnStartDay = settings.reminderWarnDay,
                        cycleDays = settings.fullChargeCycleDays
                    )

                    if (status.shouldNotifyToday && settings.lastNotifiedEpochDay != todayEpochDay) {
                        val sent = NotificationHelper.showFullChargeReminder(
                            context = appContext,
                            vehicleName = vehicle.name,
                            status = status
                        )
                        if (sent) {
                            settingsStore.update { it.copy(lastNotifiedEpochDay = todayEpochDay) }
                        }
                    }
                }

                ReminderScheduler.scheduleNextDailyCheck(
                    context = appContext,
                    hour = settings.reminderHour,
                    minute = settings.reminderMinute,
                    forceTomorrow = true
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
