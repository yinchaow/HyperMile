package com.hypermile.app.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.hypermile.app.MainActivity
import com.hypermile.app.R
import com.hypermile.app.domain.FullChargeReminderStatus
import com.hypermile.app.domain.ReminderLevel

object NotificationHelper {
    const val CHANNEL_ID = "full_charge_reminder_channel"
    private const val NOTIFICATION_ID = 1001

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "每周充满电提醒",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "距离上次充满电满 5 天起每日提醒，帮助保持磷酸铁锂电池校准"
        }
        manager.createNotificationChannel(channel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showFullChargeReminder(
        context: Context,
        vehicleName: String,
        status: FullChargeReminderStatus
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val elapsed = status.daysSinceLastFull ?: return false
        val title = when (status.level) {
            ReminderLevel.OVERDUE -> "$vehicleName 该充满一次啦（已过 $elapsed 天）"
            else -> "$vehicleName 充满预告（距上次充满已过 $elapsed 天）"
        }
        val body = when (status.level) {
            ReminderLevel.OVERDUE ->
                "已达到每周至少充满一次的周期（${status.cycleDays} 天），建议今晚插枪充满并记录满电续航。"
            else ->
                "距离 ${status.cycleDays} 天充满目标还剩 ${status.daysRemaining ?: 0} 天，可提前安排今晚谷电充满。"
        }

        postNotification(context, title, body)
        return true
    }

    fun showTestNotification(context: Context, vehicleName: String): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)
        postNotification(
            context,
            "$vehicleName 充电提醒测试",
            "通知通道正常！距上次充满满 5 天起将每天按设定时间提醒您。"
        )
        return true
    }

    private fun postNotification(context: Context, title: String, body: String) {
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_EDITOR_FULL_CHARGE, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_bolt)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    fun cancelReminderNotification(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }
}
