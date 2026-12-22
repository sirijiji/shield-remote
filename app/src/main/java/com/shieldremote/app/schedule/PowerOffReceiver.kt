package com.shieldremote.app.schedule

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.shieldremote.app.protocol.AndroidTvRemoteV2Client
import com.shieldremote.app.protocol.ConnectionStatus
import com.shieldremote.app.protocol.KeyDirection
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
            Intent.ACTION_BOOT_COMPLETED -> PowerOffSchedule.rescheduleIfEnabled(context)
            PowerOffSchedule.ACTION_POWER_OFF -> {
                PowerOffSchedule.rescheduleIfEnabled(context)
                val pendingResult = goAsync()
                val appContext = context.applicationContext
                val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
                scope.launch {
                    try {
                        sendPower(appContext, scope)
                    } catch (e: Exception) {
                        Log.w(TAG, "Scheduled power-off failed", e)
                    } finally {
                        pendingResult.finish()
                        scope.cancel()
                    }
                }
            }
        }
    }

    private suspend fun sendPower(context: Context, scope: CoroutineScope) {
        val host = PowerOffSchedule.selectedHost(context)
        if (host.isEmpty()) {
            Log.i(TAG, "Skipped scheduled power-off: no TV selected")
            return
        }
        val client = AndroidTvRemoteV2Client(context, scope)
        try {
            client.connect(host)
            val connected = withTimeoutOrNull(CONNECT_TIMEOUT_MS) {
                client.status.first { it is ConnectionStatus.Connected }
            }
            if (connected == null) {
                Log.i(TAG, "Skipped scheduled power-off: TV did not connect")
                return
            }
            client.sendKey(RemoteKey.POWER, KeyDirection.SHORT)
            delay(SEND_SETTLE_MS)
        } finally {
            client.disconnect()
        }
    }

    private companion object {
        const val TAG = "PowerOffReceiver"
        const val CONNECT_TIMEOUT_MS = 8_000L
        const val SEND_SETTLE_MS = 450L
    }
}
