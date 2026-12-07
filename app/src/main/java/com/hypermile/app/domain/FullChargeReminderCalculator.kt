package com.hypermile.app.domain

import java.time.LocalDate

enum class ReminderLevel {
    NO_RECORD,
    OK,
    WARNING,
    OVERDUE
}

data class FullChargeReminderStatus(
    val level: ReminderLevel,
    val lastFullChargeEpochDay: Long?,
    val daysSinceLastFull: Int?,
    val cycleDays: Int,
    val warnStartDay: Int,
    val daysRemaining: Int?,
    val shouldNotifyToday: Boolean
)

object FullChargeReminderCalculator {
    fun evaluate(
        lastFullChargeEpochDay: Long?,
        todayEpochDay: Long = LocalDate.now().toEpochDay(),
        warnStartDay: Int = 5,
        cycleDays: Int = 7
    ): FullChargeReminderStatus {
        val safeCycle = cycleDays.coerceAtLeast(1)
        val safeWarn = warnStartDay.coerceIn(1, safeCycle)

        if (lastFullChargeEpochDay == null) {
            return FullChargeReminderStatus(
                level = ReminderLevel.NO_RECORD,
                lastFullChargeEpochDay = null,
                daysSinceLastFull = null,
                cycleDays = safeCycle,
                warnStartDay = safeWarn,
                daysRemaining = null,
                shouldNotifyToday = false
            )
        }

        val elapsed = (todayEpochDay - lastFullChargeEpochDay).toInt().coerceAtLeast(0)
        val remaining = (safeCycle - elapsed).coerceAtLeast(0)

        val level = when {
            elapsed >= safeCycle -> ReminderLevel.OVERDUE
            elapsed >= safeWarn -> ReminderLevel.WARNING
            else -> ReminderLevel.OK
        }

        return FullChargeReminderStatus(
            level = level,
            lastFullChargeEpochDay = lastFullChargeEpochDay,
            daysSinceLastFull = elapsed,
            cycleDays = safeCycle,
            warnStartDay = safeWarn,
            daysRemaining = remaining,
            shouldNotifyToday = level == ReminderLevel.WARNING || level == ReminderLevel.OVERDUE
        )
    }
}
