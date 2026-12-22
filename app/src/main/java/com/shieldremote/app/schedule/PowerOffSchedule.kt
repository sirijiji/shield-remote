package com.shieldremote.app.schedule

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Daily power-off schedule for the selected TV. The alarm is rescheduled for the next day when it
 * fires, and after a reboot, so the app does not need to stay open.
 */
object PowerOffSchedule {

    const val KEY_ENABLED = "power_off_enabled"
    const val KEY_MINUTE = "power_off_minute"
    const val DEFAULT_MINUTE = 23 * 60
    const val ACTION_POWER_OFF = "com.shieldremote.app.action.SCHEDULED_POWER_OFF"

    private const val PREFS_NAME = "tv_remote_prefs"
    private const val KEY_LAST_IP = "last_tv_ip"
    private const val ALARM_REQUEST_CODE = 4701

    /** Next local occurrence of [minuteOfDay], today if still ahead, otherwise tomorrow. */
    fun nextTriggerAt(
        nowMillis: Long,
        minuteOfDay: Int,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val minute = minuteOfDay.coerceIn(0, MAX_MINUTE)
        val calendar = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, minute / 60)
            set(Calendar.MINUTE, minute % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (calendar.timeInMillis <= nowMillis) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        return calendar.timeInMillis
    }

    fun formatMinuteOfDay(minuteOfDay: Int): String {
        val minute = minuteOfDay.coerceIn(0, MAX_MINUTE)
        return String.format(Locale.US, "%02d:%02d", minute / 60, minute % 60)
    }

    fun schedule(context: Context, minuteOfDay: Int) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = pendingIntent(context)
        val triggerAt = nextTriggerAt(System.currentTimeMillis(), minuteOfDay)
        alarms.cancel(pendingIntent)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarms.canScheduleExactAlarms()) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        } else {
            // No special-access grant: Android may batch this alarm while the device is idle.
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }

    fun cancel(context: Context) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarms.cancel(pendingIntent(context))
    }

    fun rescheduleIfEnabled(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_ENABLED, false)) {
            schedule(context, prefs.getInt(KEY_MINUTE, DEFAULT_MINUTE))
        }
    }

    fun canScheduleExact(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).canScheduleExactAlarms()

    /** Opens Android's "Alarms & reminders" access screen when exact timing is not granted yet. */
    fun requestExactAlarmAccess(context: Context) {
        if (canScheduleExact(context)) return
        try {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            // Some OEM builds omit this screen; the inexact fallback still works.
        }
    }

    fun selectedHost(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LAST_IP, "")
            .orEmpty()
            .trim()

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, PowerOffReceiver::class.java).setAction(ACTION_POWER_OFF)
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private const val MAX_MINUTE = 23 * 60 + 59
}
