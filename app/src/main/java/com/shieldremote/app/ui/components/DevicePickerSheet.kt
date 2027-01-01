package com.shieldremote.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.WifiFind
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.shieldremote.app.R
import com.shieldremote.app.protocol.DiscoveredDevice
import com.shieldremote.app.ui.theme.RemoteTheme

@Composable
fun DevicePickerSheet(
    currentIp: String,
    connectedIp: String?,
    discoveredDevices: List<DiscoveredDevice>,
    isScanning: Boolean,
    onScanClick: () -> Unit,
    onConnect: (ip: String, name: String?) -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    var ipInput by remember { mutableStateOf(currentIp) }

    RemoteSheet(
        title = stringResource(R.string.choose_your_tv),
        subtitle = stringResource(if (isScanning) R.string.looking_on_wifi else R.string.tvs_on_wifi),
        onDismiss = onDismiss,
        action = {
            if (isScanning) {
                Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        color = scheme.primary,
                        strokeWidth = 1.5.dp,
                        modifier = Modifier.size(26.dp)
                    )
                }
            } else {
                IconSurface(Icons.Rounded.Refresh, stringResource(R.string.scan_again), onScanClick)
            }
        }
    ) {
        if (discoveredDevices.isEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.extraSmall)
                    .background(scheme.surfaceContainerHigh)
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(Icons.Rounded.WifiFind, null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(28.dp))
                Text(
                    text = stringResource(
                        if (isScanning) R.string.searching_for_tvs else R.string.no_tvs_found
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant
                )
            }
        } else {
            Group {
                discoveredDevices.forEach { device ->
                    val isConnected = device.host == connectedIp
                    GroupRow(
                        title = device.name,
                        subtitle = if (isConnected) stringResource(R.string.connected_dot_host, device.host) else device.host,
                        icon = Icons.Rounded.Tv,
                        iconBackground = if (isConnected) RemoteTheme.status.success else scheme.secondaryContainer,
                        iconTint = if (isConnected) RemoteTheme.status.onSuccess else scheme.onSecondaryContainer,
                        onClick = { onConnect(device.host, device.name) },
                        trailing = {
                            if (isConnected) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = stringResource(R.string.connected),
                                    tint = RemoteTheme.status.success,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    )
                }
            }
        }

        SectionLabel(stringResource(R.string.connect_by_ip))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = ipInput,
                onValueChange = { ipInput = it.trim() },
                singleLine = true,
                label = { Text(stringResource(R.string.ip_address)) },
                placeholder = { Text(stringResource(R.string.ip_placeholder)) },
                shape = MaterialTheme.shapes.extraSmall,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { if (ipInput.isNotEmpty()) onConnect(ipInput, null) }),
                modifier = Modifier.weight(1f)
            )
            IconSurface(
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                description = stringResource(R.string.connect),
                onClick = { onConnect(ipInput, null) },
                enabled = ipInput.isNotEmpty(),
                size = 48.dp,
                color = scheme.primary,
                contentColor = scheme.onPrimary
            )
        }
    }
}
