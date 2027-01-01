package com.shieldremote.app.ui.components

import com.shieldremote.app.ui.theme.PairingCodeTextStyle
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.shieldremote.app.R
import com.shieldremote.app.ui.theme.Motion

private const val CodeLength = 6

/** Pairing code entry: six cells that fill as you type, and it submits itself on the sixth. */
@Composable
fun PairingSheet(
    deviceName: String,
    error: String?,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var code by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val scheme = MaterialTheme.colorScheme
    val pairingCodeDescription = stringResource(R.string.pairing_code)

    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    RemoteSheet(
        title = stringResource(R.string.enter_code_title),
        subtitle = stringResource(R.string.pairing_subtitle, deviceName),
        onDismiss = onDismiss
    ) {
        BasicTextField(
            value = code,
            onValueChange = { input ->
                // The TV's code is hexadecimal (0-9, A-F).
                val filtered = input.filter { it in "0123456789abcdefABCDEF" }.uppercase().take(CodeLength)
                val completed = filtered.length == CodeLength && code.length < CodeLength
                code = filtered
                if (completed) onConfirm(filtered)
            },
            singleLine = true,
            cursorBrush = SolidColor(Color.Transparent),
            textStyle = TextStyle(color = Color.Transparent),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { if (code.length == CodeLength) onConfirm(code) }),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .semantics { contentDescription = pairingCodeDescription },
            decorationBox = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(CodeLength) { i ->
                        CodeCell(
                            char = code.getOrNull(i),
                            active = i == code.length,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        )

        if (!error.isNullOrBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = error,
                color = scheme.onErrorContainer,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(scheme.errorContainer, MaterialTheme.shapes.extraSmall)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .semantics { liveRegion = LiveRegionMode.Assertive }
            )
        }
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            ExpressiveButton(stringResource(R.string.cancel), onDismiss, tone = ButtonTone.Tonal, modifier = Modifier.weight(1f))
            ExpressiveButton(
                text = stringResource(R.string.pair),
                onClick = { onConfirm(code) },
                enabled = code.length == CodeLength,
                modifier = Modifier.weight(1.4f)
            )
        }
    }
}

@Composable
private fun CodeCell(char: Char?, active: Boolean, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    val filled = char != null
    val pop = animateFloatAsState(if (filled) 1f else 0f, Motion.fastSpatial(), label = "pop")
    val container by animateColorAsState(
        targetValue = if (filled) scheme.surfaceContainerHigh else Color.Transparent,
        animationSpec = Motion.effects(),
        label = "cell"
    )
    val shape = MaterialTheme.shapes.extraSmall
    Box(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(container)
            .border(1.dp, if (active) scheme.primary else scheme.outlineVariant, shape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = char?.toString() ?: "",
            color = if (active) scheme.primary else scheme.onSurface,
            style = PairingCodeTextStyle,
            maxLines = 1,
            modifier = Modifier.graphicsLayer {
                val s = 0.6f + 0.4f * pop.value
                scaleX = s
                scaleY = s
            }
        )
    }
}
