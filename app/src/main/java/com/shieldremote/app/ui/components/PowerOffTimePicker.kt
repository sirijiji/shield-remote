package com.shieldremote.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.shieldremote.app.R

/** Square Material time picker used by the daily power-off schedule. 24-hour clock. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PowerOffTimePickerDialog(
    initialMinuteOfDay: Int,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val minute = initialMinuteOfDay.coerceIn(0, 23 * 60 + 59)
    val state = rememberTimePickerState(
        initialHour = minute / 60,
        initialMinute = minute % 60,
        is24Hour = true
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraSmall,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(
                text = stringResource(R.string.settings_power_off_time),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TimePicker(state = state)
            }
        },
        confirmButton = {
            ExpressiveButton(
                text = stringResource(R.string.set_time),
                onClick = { onConfirm(state.hour * 60 + state.minute) },
                height = 48.dp
            )
        },
        dismissButton = {
            ExpressiveButton(
                text = stringResource(R.string.cancel),
                onClick = onDismiss,
                tone = ButtonTone.Tonal,
                height = 48.dp
            )
        }
    )
}
