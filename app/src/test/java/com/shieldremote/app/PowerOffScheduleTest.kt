package com.shieldremote.app

import com.shieldremote.app.schedule.PowerOffSchedule
import com.shieldremote.app.schedule.ScheduleDecision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class PowerOffScheduleTest {

    private val utc = TimeZone.getTimeZone("UTC")

    private fun millis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
        Calendar.getInstance(utc).apply {
            set(year, month - 1, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    @Test
    fun nextTriggerStaysTodayWhenTimeIsAhead() {
        val now = millis(2026, 3, 10, 21, 0)
        assertEquals(
            millis(2026, 3, 10, 23, 0),
            PowerOffSchedule.nextTriggerAt(now, 23 * 60, utc)
        )
    }

    @Test
    fun nextTriggerMovesToTomorrowWhenTimeHasPassed() {
        val now = millis(2026, 3, 10, 23, 30)
        assertEquals(
            millis(2026, 3, 11, 23, 0),
            PowerOffSchedule.nextTriggerAt(now, 23 * 60, utc)
        )
    }

    @Test
    fun nextTriggerMovesToTomorrowWhenTimeEqualsNow() {
        val now = millis(2026, 3, 10, 23, 0)
        assertEquals(
            millis(2026, 3, 11, 23, 0),
            PowerOffSchedule.nextTriggerAt(now, 23 * 60, utc)
        )
    }

    @Test
    fun minuteOfDayIsClampedAndFormatted() {
        assertEquals("00:00", PowerOffSchedule.formatMinuteOfDay(-10))
        assertEquals("23:59", PowerOffSchedule.formatMinuteOfDay(5000))
        assertEquals("07:05", PowerOffSchedule.formatMinuteOfDay(7 * 60 + 5))
    }

    @Test
    fun exactAlarmIsUsedOnPreSWithoutSpecialAccess() {
        assertTrue(PowerOffSchedule.shouldUseExactAlarm(30, canScheduleExact = false))
        assertFalse(PowerOffSchedule.shouldUseExactAlarm(31, canScheduleExact = false))
        assertTrue(PowerOffSchedule.shouldUseExactAlarm(31, canScheduleExact = true))
    }

    @Test
    fun ensureSkipsWhenDisabled() {
        assertEquals(
            ScheduleDecision.None,
            PowerOffSchedule.scheduleDecision(
                enabled = false,
                hasPendingAlarm = false,
                exactNow = true,
                scheduledExact = false,
                storedTriggerAt = 0L,
                nowMillis = 1000L
            )
        )
    }

    @Test
    fun ensureSchedulesNextWhenNoAlarmIsPending() {
        assertEquals(
            ScheduleDecision.ScheduleNext,
            PowerOffSchedule.scheduleDecision(
                enabled = true,
                hasPendingAlarm = false,
                exactNow = true,
                scheduledExact = false,
                storedTriggerAt = 0L,
                nowMillis = 1000L
            )
        )
    }

    @Test
    fun ensureLeavesPendingAlarmAloneWhenExactnessIsUnchanged() {
        assertEquals(
            ScheduleDecision.None,
            PowerOffSchedule.scheduleDecision(
                enabled = true,
                hasPendingAlarm = true,
                exactNow = false,
                scheduledExact = false,
                storedTriggerAt = 5000L,
                nowMillis = 1000L
            )
        )
    }

    @Test
    fun ensureUpgradesFuturePendingAlarmWhenExactAccessArrives() {
        assertEquals(
            ScheduleDecision.RescheduleAt(5000L),
            PowerOffSchedule.scheduleDecision(
                enabled = true,
                hasPendingAlarm = true,
                exactNow = true,
                scheduledExact = false,
                storedTriggerAt = 5000L,
                nowMillis = 1000L
            )
        )
    }

    @Test
    fun ensureKeepsDelayedPendingAlarmWhenExactAccessArrives() {
        assertEquals(
            ScheduleDecision.None,
            PowerOffSchedule.scheduleDecision(
                enabled = true,
                hasPendingAlarm = true,
                exactNow = true,
                scheduledExact = false,
                storedTriggerAt = 500L,
                nowMillis = 1000L
            )
        )
    }

    @Test
    fun retryAttemptsStopAfterMaxTries() {
        assertEquals(1, PowerOffSchedule.retryAttemptAfterFailure(0, maxAttempts = 3))
        assertEquals(2, PowerOffSchedule.retryAttemptAfterFailure(1, maxAttempts = 3))
        assertNull(PowerOffSchedule.retryAttemptAfterFailure(2, maxAttempts = 3))
    }
}
