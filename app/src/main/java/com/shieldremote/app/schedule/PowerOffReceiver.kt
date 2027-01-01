package com.shieldremote.app.schedule

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.shieldremote.app.protocol.AndroidTvRemoteV2Client
import com.shieldremote.app.protocol.ConnectionStatus
import com.shieldremote.app.protocol.KeyDirection
import com.shieldremote.app.protocol.RemoteClientHolder
import com.shieldremote.app.protocol.RemoteKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Fires the daily power-off alarm and reschedules the next occurrence, even if the app is closed.
 * The Power key is sent through the same protocol client the foreground remote uses.
 */
class PowerOffReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> PowerOffSchedule.rescheduleIfEnabled(context)

            PowerOffSchedule.ACTION_POWER_OFF -> {
                if (!PowerOffSchedule.isEnabled(context)) {
                    PowerOffSchedule.cancel(context)
                    return
                }
                PowerOffSchedule.rescheduleIfEnabled(context)
                startPowerOff(context, attempt = 0)
            }

            PowerOffSchedule.ACTION_POWER_OFF_RETRY -> {
                if (!PowerOffSchedule.isEnabled(context)) {
                    PowerOffSchedule.cancelRetry(context)
                    return
                }
                val attempt = intent.getIntExtra(PowerOffSchedule.EXTRA_RETRY_ATTEMPT, 1)
                startPowerOff(context, attempt)
            }
        }
    }

    private fun startPowerOff(context: Context, attempt: Int) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope.launch {
            var done = false
            try {
                done = sendPower(appContext, scope)
            } catch (e: Exception) {
                Log.w(TAG, "Scheduled power-off failed (attempt $attempt)", e)
            } finally {
                if (done) {
                    PowerOffSchedule.cancelRetry(appContext)
                } else {
                    val nextAttempt = PowerOffSchedule.retryAttemptAfterFailure(attempt)
                    if (nextAttempt != null) {
                        Log.i(TAG, "Retrying scheduled power-off (attempt $nextAttempt)")
                        PowerOffSchedule.scheduleRetry(appContext, nextAttempt)
                    } else {
                        Log.w(TAG, "Giving up scheduled power-off after ${attempt + 1} attempts")
                        PowerOffSchedule.cancelRetry(appContext)
                    }
                }
                pendingResult.finish()
                scope.cancel()
            }
        }
    }

    /** Returns true when the attempt is finished (sent or nothing to do), false to retry later. */
    private suspend fun sendPower(context: Context, scope: CoroutineScope): Boolean {
        val host = PowerOffSchedule.selectedHost(context)
        if (host.isEmpty()) {
            Log.i(TAG, "Skipped scheduled power-off: no TV selected")
            return true
        }

        // Reuse the foreground session when it is already connected to the same TV.
        val existing = RemoteClientHolder.current
        val existingStatus = existing?.status?.value
        if (existing != null && existingStatus is ConnectionStatus.Connected && existingStatus.host == host) {
            existing.sendKey(RemoteKey.POWER, KeyDirection.SHORT)
            delay(SEND_SETTLE_MS)
            return true
        }

        val client = AndroidTvRemoteV2Client(context, scope)
        try {
            client.connect(host)
            val status = withTimeoutOrNull(CONNECT_TIMEOUT_MS) {
                client.status.first {
                    it is ConnectionStatus.Connected ||
                        it is ConnectionStatus.Error ||
                        it is ConnectionStatus.NeedsPairing
                }
            }
            if (status !is ConnectionStatus.Connected) {
                Log.i(TAG, "Scheduled power-off could not connect to TV: $status")
                return false
            }
            client.sendKey(RemoteKey.POWER, KeyDirection.SHORT)
            delay(SEND_SETTLE_MS)
            return true
        } finally {
            client.disconnect()
        }
    }

    private companion object {
        const val TAG = "PowerOffReceiver"
        const val CONNECT_TIMEOUT_MS = 5_000L
        const val SEND_SETTLE_MS = 450L
    }
}
