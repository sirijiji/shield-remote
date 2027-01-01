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

internal sealed interface ScheduleDecision {
    data object None : ScheduleDecision
    data object ScheduleNext : ScheduleDecision
    data class RescheduleAt(val triggerAt: Long) : ScheduleDecision
}

/**
 * Daily power-off schedule for the selected TV. The alarm is rescheduled for the next day when it
 * fires, and after a reboot, so the app does not need to stay open.
 */
object PowerOffSchedule {

    const val KEY_ENABLED = "power_off_enabled"
    const val KEY_MINUTE = "power_off_minute"
    const val DEFAULT_MINUTE = 23 * 60
    const val ACTION_POWER_OFF = "com.shieldremote.app.action.SCHEDULED_POWER_OFF"
    const val ACTION_POWER_OFF_RETRY = "com.shieldremote.app.action.SCHEDULED_POWER_OFF_RETRY"
    const val EXTRA_RETRY_ATTEMPT = "retry_attempt"
    const val MAX_ATTEMPTS = 3
    const val RETRY_DELAY_MS = 2 * 60 * 1000L

    private const val PREFS_NAME = "tv_remote_prefs"
    private const val KEY_LAST_IP = "last_tv_ip"
    private const val KEY_NEXT_TRIGGER = "power_off_next_trigger"
    private const val KEY_SCHEDULED_EXACT = "power_off_scheduled_exact"
    private const val ALARM_REQUEST_CODE = 4701
    private const val RETRY_REQUEST_CODE = 4702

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

    internal fun shouldUseExactAlarm(sdkInt: Int, canScheduleExact: Boolean): Boolean =
        sdkInt < Build.VERSION_CODES.S || canScheduleExact

    internal fun scheduleDecision(
        enabled: Boolean,
        hasPendingAlarm: Boolean,
        exactNow: Boolean,
        scheduledExact: Boolean,
        storedTriggerAt: Long,
        nowMillis: Long
    ): ScheduleDecision = when {
        !enabled -> ScheduleDecision.None
        !hasPendingAlarm -> ScheduleDecision.ScheduleNext
        // Exact access was just granted and the pending alarm is still ahead: keep its time but
        // upgrade it. If it is already due/overdue, leave it alone so today's alarm is not lost.
        exactNow != scheduledExact && storedTriggerAt > nowMillis ->
            ScheduleDecision.RescheduleAt(storedTriggerAt)
        else -> ScheduleDecision.None
    }

    /** Index of the next retry after a failed [attempt] (0-based), or null when exhausted. */
    internal fun retryAttemptAfterFailure(
        attempt: Int,
        maxAttempts: Int = MAX_ATTEMPTS
    ): Int? = if (attempt + 1 < maxAttempts) attempt + 1 else null

    fun schedule(context: Context, minuteOfDay: Int, nowMillis: Long = System.currentTimeMillis()) {
        val triggerAt = nextTriggerAt(nowMillis, minuteOfDay)
        cancelRetry(context)
        val exact = useExactAlarmFor(context)
        applyAlarm(context, triggerAt, exact)
        prefs(context).edit()
            .putLong(KEY_NEXT_TRIGGER, triggerAt)
            .putBoolean(KEY_SCHEDULED_EXACT, exact)
            .apply()
    }

    /**
     * Re-arms the alarm when it is missing (fresh install, force-stop, upgrade) or upgrades an
     * existing pending inexact alarm after exact-alarm access is granted, without cancelling a
     * delayed alarm that is already due.
     */
    fun ensureScheduled(context: Context, nowMillis: Long = System.currentTimeMillis()) {
        val prefs = prefs(context)
        if (!prefs.getBoolean(KEY_ENABLED, false)) return
        val exactNow = useExactAlarmFor(context)
        val hasPending = dailyPendingIntentOrNull(context) != null
        val storedTrigger = prefs.getLong(KEY_NEXT_TRIGGER, 0L)
        val storedExact = prefs.getBoolean(KEY_SCHEDULED_EXACT, false)
        when (val decision = scheduleDecision(
            enabled = true,
            hasPendingAlarm = hasPending,
            exactNow = exactNow,
            scheduledExact = storedExact,
            storedTriggerAt = storedTrigger,
            nowMillis = nowMillis
        )) {
            ScheduleDecision.None -> Unit
            ScheduleDecision.ScheduleNext -> schedule(context, prefs.getInt(KEY_MINUTE, DEFAULT_MINUTE), nowMillis)
            is ScheduleDecision.RescheduleAt -> {
                applyAlarm(context, decision.triggerAt, exactNow)
                prefs.edit()
                    .putBoolean(KEY_SCHEDULED_EXACT, exactNow)
                    .apply()
            }
        }
    }

    fun cancel(context: Context) {
        val alarms = alarms(context)
        alarms.cancel(dailyPendingIntent(context))
        cancelRetry(context)
        prefs(context).edit()
            .remove(KEY_NEXT_TRIGGER)
            .remove(KEY_SCHEDULED_EXACT)
            .apply()
    }

    fun rescheduleIfEnabled(context: Context) {
        val prefs = prefs(context)
        if (prefs.getBoolean(KEY_ENABLED, false)) {
            cancelRetry(context)
            schedule(context, prefs.getInt(KEY_MINUTE, DEFAULT_MINUTE))
        }
    }

    fun isEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ENABLED, false)

    fun scheduleRetry(context: Context, attempt: Int) {
        val alarms = alarms(context)
        val triggerAt = System.currentTimeMillis() + RETRY_DELAY_MS
        val pendingIntent = retryPendingIntent(context, attempt)
        if (useExactAlarmFor(context)) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        } else {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }

    fun cancelRetry(context: Context) {
        val existing = PendingIntent.getBroadcast(
            context,
            RETRY_REQUEST_CODE,
            retryIntent(context),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        alarms(context).cancel(existing)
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
        prefs(context)
            .getString(KEY_LAST_IP, "")
            .orEmpty()
            .trim()

    private fun useExactAlarmFor(context: Context): Boolean =
        shouldUseExactAlarm(Build.VERSION.SDK_INT, canScheduleExact(context))

    private fun applyAlarm(context: Context, triggerAt: Long, exact: Boolean) {
        val alarms = alarms(context)
        val pendingIntent = dailyPendingIntent(context)
        alarms.cancel(pendingIntent)
        if (exact) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        } else {
            // No special-access grant: Android may batch this alarm while the device is idle.
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun alarms(context: Context) =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    private fun dailyIntent(context: Context): Intent =
        Intent(context, PowerOffReceiver::class.java).setAction(ACTION_POWER_OFF)

    private fun dailyPendingIntent(context: Context): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            dailyIntent(context),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    private fun dailyPendingIntentOrNull(context: Context): PendingIntent? =
        PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            dailyIntent(context),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )

    private fun retryIntent(context: Context): Intent =
        Intent(context, PowerOffReceiver::class.java).setAction(ACTION_POWER_OFF_RETRY)

    private fun retryPendingIntent(context: Context, attempt: Int): PendingIntent {
        val intent = retryIntent(context).putExtra(EXTRA_RETRY_ATTEMPT, attempt)
        return PendingIntent.getBroadcast(
            context,
            RETRY_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private const val MAX_MINUTE = 23 * 60 + 59
}
