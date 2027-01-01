package com.shieldremote.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.shieldremote.app.R
import com.shieldremote.app.ui.ControlMode
import com.shieldremote.app.ui.theme.Motion

data class SegmentOption<T>(val value: T, val label: String, val icon: ImageVector? = null)

/**
 * Segmented choice for the settings sheet: a recessed grey track with an ink selected cell and a
 * green selection outline, using the shared shape tokens.
 */
@Composable
fun <T> SegmentedPills(
    options: List<SegmentOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 48.dp,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest
) {
    val scheme = MaterialTheme.colorScheme
    val haptic = rememberHaptic()
    val index = options.indexOfFirst { it.value == selected }.coerceAtLeast(0)

    Column(modifier = modifier.fillMaxWidth()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = height)
                .clip(MaterialTheme.shapes.small)
                .background(trackColor)
                .padding(2.dp)
        ) {
            val segment = maxWidth / options.size
            val x by animateDpAsState(segment * index, Motion.spatial(), label = "segmentX")

            Box(modifier = Modifier.matchParentSize()) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(x.roundToPx(), 0) }
                        .width(segment)
                        .fillMaxHeight()
                        .clip(MaterialTheme.shapes.extraSmall)
                        .background(scheme.surfaceContainerLow)
                        .border(1.dp, scheme.primary, MaterialTheme.shapes.extraSmall)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = (height - 4.dp).coerceAtLeast(0.dp))
                    .selectableGroup()
            ) {
                options.forEach { option ->
                    val isSelected = option.value == selected
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) scheme.onSurface else scheme.onSurfaceVariant,
                        animationSpec = Motion.effects(),
                        label = "segmentTint"
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .selectable(
                                selected = isSelected,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(),
                                role = Role.RadioButton
                            ) {
                                if (!isSelected) {
                                    haptic(HapticFeedbackType.TextHandleMove)
                                    onSelect(option.value)
                                }
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                    ) {
                        Text(
                            text = option.label,
                            color = tint,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 2,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

/** Trackpad | D-pad, for the settings sheet. */
@Composable
fun ModeSwitch(
    mode: ControlMode,
    onModeChange: (ControlMode) -> Unit,
    modifier: Modifier = Modifier,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest
) {
    SegmentedPills(
        options = listOf(
            SegmentOption(ControlMode.SWIPE, stringResource(R.string.mode_trackpad)),
            SegmentOption(ControlMode.DPAD, stringResource(R.string.mode_dpad))
        ),
        selected = mode,
        onSelect = onModeChange,
        modifier = modifier,
        height = 48.dp,
        trackColor = trackColor
    )
}
