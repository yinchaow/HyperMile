package com.hypermile.app.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.hypermile.app.data.preferences.AppSettings
import java.time.LocalDateTime
import java.time.ZoneId

object ReminderScheduler {
    private const val REQUEST_CODE = 2026

    fun syncSchedule(context: Context, settings: AppSettings) {
        if (!settings.reminderEnabled) {
            cancel(context)
            return
        }
        scheduleNextDailyCheck(context, settings.reminderHour, settings.reminderMinute)
    }

    fun scheduleNextDailyCheck(
        context: Context,
        hour: Int,
        minute: Int,
        forceTomorrow: Boolean = false
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildPendingIntent(context)

        val now = LocalDateTime.now()
        var target = now.withHour(hour.coerceIn(0, 23))
            .withMinute(minute.coerceIn(0, 59))
            .withSecond(0)
            .withNano(0)

        if (forceTomorrow || !target.isAfter(now)) {
            target = target.plusDays(1)
        }

        val triggerAtMillis = target.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(buildPendingIntent(context))
    }

    private fun buildPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
