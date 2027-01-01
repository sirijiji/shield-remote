package com.shieldremote.app.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.shieldremote.app.R
import com.shieldremote.app.protocol.ConnectionStatus

/**
 * Shown instead of the pad when the remote cannot drive a TV. Same visual language as the SHIELD
 * app: flat, centred, one green action.
 */
@Composable
fun ConnectionStage(
    status: ConnectionStatus,
    deviceName: String,
    hasTv: Boolean,
    isScanning: Boolean,
    onRetry: () -> Unit,
    onChooseTv: () -> Unit,
    onRePair: () -> Unit,
    onEnterCode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val isError = status is ConnectionStatus.Error
    val busy = status is ConnectionStatus.Connecting || (status !is ConnectionStatus.Error && isScanning)

    val title: String
    val body: String
    when (status) {
        is ConnectionStatus.Connecting -> {
            title = stringResource(R.string.connecting_to, deviceName)
            body = stringResource(R.string.connecting_body)
        }
        is ConnectionStatus.NeedsPairing -> {
            title = stringResource(R.string.enter_code_title)
            body = stringResource(R.string.enter_code_body)
        }
        is ConnectionStatus.Error -> {
            title = stringResource(R.string.cant_reach, deviceName)
            body = stringResource(R.string.cant_reach_body)
        }
        else -> if (hasTv) {
            title = stringResource(R.string.not_connected_title)
            body = stringResource(R.string.device_off_network, deviceName)
        } else {
            title = stringResource(R.string.no_tv_selected)
            body = if (isScanning) stringResource(R.string.looking_for_tvs)
            else stringResource(R.string.select_tv_prompt)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Tv,
            contentDescription = null,
            tint = if (isError) scheme.error else scheme.onSurfaceVariant,
            modifier = Modifier.size(44.dp)
        )
        Spacer(Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = scheme.onSurface
        )
        if (busy) {
            Spacer(Modifier.height(16.dp))
            LinearProgressIndicator(
                color = scheme.primary,
                trackColor = scheme.outlineVariant,
                modifier = Modifier
                    .widthIn(max = 200.dp)
                    .height(2.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant,
            modifier = Modifier.widthIn(max = 300.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))

        when (status) {
            is ConnectionStatus.Connecting ->
                ExpressiveButton(stringResource(R.string.choose_another_tv), onChooseTv, tone = ButtonTone.Tonal, modifier = Modifier.fillMaxWidth())

            is ConnectionStatus.NeedsPairing -> {
                ExpressiveButton(stringResource(R.string.enter_code_button), onEnterCode, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                ExpressiveButton(stringResource(R.string.choose_another_tv), onChooseTv, tone = ButtonTone.Tonal, modifier = Modifier.fillMaxWidth())
            }

            is ConnectionStatus.Error -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ExpressiveButton(stringResource(R.string.try_again), onRetry, icon = Icons.Rounded.Refresh, modifier = Modifier.weight(1.2f))
                    ExpressiveButton(stringResource(R.string.pair_again), onRePair, tone = ButtonTone.Tonal, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                ExpressiveButton(stringResource(R.string.choose_another_tv), onChooseTv, tone = ButtonTone.Plain, modifier = Modifier.fillMaxWidth())
            }

            else -> if (hasTv) {
                ExpressiveButton(stringResource(R.string.connect), onRetry, icon = Icons.Rounded.Refresh, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                ExpressiveButton(stringResource(R.string.choose_another_tv), onChooseTv, tone = ButtonTone.Plain, modifier = Modifier.fillMaxWidth())
            } else {
                ExpressiveButton(stringResource(R.string.choose_tv), onChooseTv, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
