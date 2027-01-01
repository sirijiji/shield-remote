package com.shieldremote.app.ui.components

import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.focusable
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.shieldremote.app.R
import com.shieldremote.app.protocol.RemoteKey

/**
 * Inline "type on TV" panel docked above the keyboard. Text is mirrored to the TV as you type:
 * new characters are sent, removed ones become backspaces.
 */
@Composable
fun TypePanel(
    initialText: String,
    hint: String?,
    onSendText: (String) -> Unit,
    onKey: (RemoteKey) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val haptic = rememberHaptic()
    val keyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    // Starts with whatever the TV field already holds, so deleting works from the right place.
    var field by remember { mutableStateOf(TextFieldValue(initialText, TextRange(initialText.length))) }
    val text = field.text
    fun setText(value: String) {
        field = TextFieldValue(value, TextRange(value.length))
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboard?.show()
    }

    fun close() {
        keyboard?.hide()
        onClose()
    }

    fun submit() {
        onKey(RemoteKey.ENTER)
        close()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraSmall)
            .background(scheme.surfaceContainer)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextField(
                value = field,
                onValueChange = { newValue ->
                    val newText = newValue.text
                    // Read the live state, not the value from the last frame: several edits can
                    // arrive before a recomposition.
                    val oldText = field.text
                    // Send only what changed: backspaces for removed chars, then the new tail.
                    var common = 0
                    while (common < oldText.length && common < newText.length && oldText[common] == newText[common]) common++
                    repeat(oldText.length - common) { onKey(RemoteKey.BACKSPACE) }
                    val added = newText.substring(common)
                    if (added.isNotEmpty()) onSendText(added)
                    field = newValue
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium,
                placeholder = {
                    Text(
                        text = hint?.takeIf { it.isNotBlank() } ?: stringResource(R.string.type_panel_placeholder),
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 2
                    )
                },
                shape = MaterialTheme.shapes.extraSmall,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = scheme.surfaceContainerHighest,
                    unfocusedContainerColor = scheme.surfaceContainerHighest,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester)
            )
            IconSurface(
                icon = Icons.Rounded.Close,
                description = stringResource(R.string.close_typing),
                onClick = { close() },
                size = 48.dp,
                color = Color.Transparent,
                contentColor = scheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HoldKey(
                description = stringResource(R.string.delete_on_tv),
                modifier = Modifier.weight(1f),
                onTick = {
                    haptic(HapticFeedbackType.TextHandleMove)
                    if (field.text.isNotEmpty()) setText(field.text.dropLast(1))
                    onKey(RemoteKey.BACKSPACE)
                }
            )
            ExpressiveButton(
                text = stringResource(R.string.clear),
                tone = ButtonTone.Tonal,
                enabled = text.isNotEmpty(),
                height = 52.dp,
                modifier = Modifier.weight(1f),
                onClick = {
                    repeat(field.text.length) { onKey(RemoteKey.BACKSPACE) }
                    setText("")
                }
            )
            ExpressiveButton(
                text = stringResource(R.string.enter),
                icon = Icons.AutoMirrored.Rounded.KeyboardReturn,
                height = 52.dp,
                modifier = Modifier.weight(1.3f),
                onClick = { submit() }
            )
        }
    }
}

/** Delete key: fires immediately and keeps repeating while held; keyboard and TalkBack can use it too. */
@Composable
private fun HoldKey(
    description: String,
    modifier: Modifier = Modifier,
    onTick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var pressed by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    val deleteLabel = stringResource(R.string.action_delete_char)
    val deleteRepeatLabel = stringResource(R.string.action_delete_repeatedly)

    fun repeatFor(millis: Long) {
        scope.launch {
            val job = launchKeyRepeat(initialDelayMs = 400L, intervalMs = 70L, fireFirst = true, tick = onTick)
            delay(millis)
            job.cancel()
        }
    }

    Row(
        modifier = modifier
            .heightIn(min = 52.dp)
            .pressMorph(pressed)
            .then(if (focused) Modifier.border(1.dp, scheme.primary) else Modifier)
            .background(scheme.surfaceContainerHighest)
            .semantics {
                contentDescription = description
                role = Role.Button
                onClick(label = deleteLabel) { onTick(); true }
                onLongClick(label = deleteRepeatLabel) { repeatFor(900L); true }
            }
            .onFocusChanged { focused = it.isFocused }
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown &&
                    (event.key == Key.Enter || event.key == Key.Spacebar)
                ) {
                    onTick()
                    true
                } else false
            }
            .focusable()
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    val job = scope.launchKeyRepeat(initialDelayMs = 400L, intervalMs = 70L, fireFirst = true, tick = onTick)
                    try {
                        while (true) {
                            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                change.consume()
                                break
                            }
                        }
                    } finally {
                        job.cancel()
                        pressed = false
                    }
                }
            },
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.AutoMirrored.Rounded.Backspace, null, tint = scheme.onSurface, modifier = Modifier.size(20.dp))
        Text(
            text = stringResource(R.string.delete),
            color = scheme.onSurface,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 2
        )
    }
}
