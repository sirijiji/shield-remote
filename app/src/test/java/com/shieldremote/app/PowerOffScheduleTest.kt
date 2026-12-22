package com.shieldremote.app

import com.shieldremote.app.schedule.PowerOffSchedule
import org.junit.Assert.assertEquals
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
}
