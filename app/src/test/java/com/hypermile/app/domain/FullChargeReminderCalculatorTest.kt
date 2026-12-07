package com.hypermile.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class FullChargeReminderCalculatorTest {

    private val today = LocalDate.of(2026, 12, 10).toEpochDay()

    @Test
    fun noFullChargeRecord_returnsNoRecordAndDoesNotNotify() {
        val status = FullChargeReminderCalculator.evaluate(
            lastFullChargeEpochDay = null,
            todayEpochDay = today,
            warnStartDay = 5,
            cycleDays = 7
        )
        assertEquals(ReminderLevel.NO_RECORD, status.level)
        assertNull(status.daysSinceLastFull)
        assertFalse(status.shouldNotifyToday)
    }

    @Test
    fun days0Through4_areOkAndSilent() {
        for (elapsed in 0..4) {
            val status = FullChargeReminderCalculator.evaluate(
                lastFullChargeEpochDay = today - elapsed,
                todayEpochDay = today,
                warnStartDay = 5,
                cycleDays = 7
            )
            assertEquals("elapsed=$elapsed", ReminderLevel.OK, status.level)
            assertEquals(elapsed, status.daysSinceLastFull)
            assertEquals(7 - elapsed, status.daysRemaining)
            assertFalse(status.shouldNotifyToday)
        }
    }

    @Test
    fun days5And6_triggerDailyWarningNotification() {
        for (elapsed in 5..6) {
            val status = FullChargeReminderCalculator.evaluate(
                lastFullChargeEpochDay = today - elapsed,
                todayEpochDay = today,
                warnStartDay = 5,
                cycleDays = 7
            )
            assertEquals("elapsed=$elapsed", ReminderLevel.WARNING, status.level)
            assertEquals(elapsed, status.daysSinceLastFull)
            assertEquals(7 - elapsed, status.daysRemaining)
            assertTrue(status.shouldNotifyToday)
        }
    }

    @Test
    fun day7AndBeyond_triggerOverdueDailyNotification() {
        for (elapsed in listOf(7, 8, 12)) {
            val status = FullChargeReminderCalculator.evaluate(
                lastFullChargeEpochDay = today - elapsed,
                todayEpochDay = today,
                warnStartDay = 5,
                cycleDays = 7
            )
            assertEquals("elapsed=$elapsed", ReminderLevel.OVERDUE, status.level)
            assertEquals(elapsed, status.daysSinceLastFull)
            assertEquals(0, status.daysRemaining)
            assertTrue(status.shouldNotifyToday)
        }
    }

    @Test
    fun futureDateClampsElapsedToZero() {
        val status = FullChargeReminderCalculator.evaluate(
            lastFullChargeEpochDay = today + 2,
            todayEpochDay = today
        )
        assertEquals(ReminderLevel.OK, status.level)
        assertEquals(0, status.daysSinceLastFull)
        assertFalse(status.shouldNotifyToday)
    }
}
