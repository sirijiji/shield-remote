package com.shieldremote.app.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.ImportContacts
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shieldremote.app.R
import com.shieldremote.app.schedule.PowerOffSchedule
import com.shieldremote.app.ui.ControlMode
import com.shieldremote.app.ui.ThemeMode
import com.shieldremote.app.ui.theme.Motion
import com.shieldremote.app.ui.theme.supportsDynamicColor

@Composable
fun SettingsSheet(
    controlMode: ControlMode,
    themeMode: ThemeMode,
    isDark: Boolean,
    pureBlack: Boolean,
    dynamicColor: Boolean,
    hapticsEnabled: Boolean,
    volumeKeysControlTv: Boolean,
    autoKeyboard: Boolean,
    autoUpdateCheck: Boolean,
    hasTv: Boolean,
    powerOffEnabled: Boolean,
    powerOffMinute: Int,
    versionName: String,
    onControlModeChange: (ControlMode) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onPureBlackChange: (Boolean) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onVolumeKeysChange: (Boolean) -> Unit,
    onAutoKeyboardChange: (Boolean) -> Unit,
    onAutoUpdateCheckChange: (Boolean) -> Unit,
    onPowerOffEnabledChange: (Boolean) -> Unit,
    onPowerOffMinuteChange: (Int) -> Unit,
    onAddApp: () -> Unit,
    onTvInput: () -> Unit,
    onSwitchTv: () -> Unit,
    onRePair: () -> Unit,
    onTutorial: () -> Unit,
    onCheckUpdate: () -> Unit,
    onDismiss: () -> Unit
) {
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    var showPowerOffTimePicker by rememberSaveable { mutableStateOf(false) }
    val themeOptions = listOf(
        SegmentOption(ThemeMode.SYSTEM, stringResource(R.string.theme_system)),
        SegmentOption(ThemeMode.LIGHT, stringResource(R.string.theme_light)),
        SegmentOption(ThemeMode.DARK, stringResource(R.string.theme_dark))
    )

    RemoteSheet(title = stringResource(R.string.settings), onDismiss = onDismiss) {
        Group {
            GroupRow(
                title = stringResource(R.string.settings_control_style),
                subtitle = stringResource(R.string.settings_control_style_sub),
                icon = Icons.Rounded.Gamepad,
                below = {
                    ModeSwitch(controlMode, onControlModeChange, Modifier.fillMaxWidth(), trackColor = track)
                }
            )
            ToggleRow(
                Icons.Rounded.Vibration,
                stringResource(R.string.settings_haptic),
                stringResource(R.string.settings_haptic_sub),
                hapticsEnabled,
                onHapticsChange
            )
            ToggleRow(
                Icons.AutoMirrored.Rounded.VolumeUp,
                stringResource(R.string.settings_volume_keys),
                stringResource(R.string.settings_volume_keys_sub),
                volumeKeysControlTv,
                onVolumeKeysChange
            )
            ToggleRow(
                Icons.Rounded.Keyboard,
                stringResource(R.string.settings_auto_keyboard),
                stringResource(R.string.settings_auto_keyboard_sub),
                autoKeyboard,
                onAutoKeyboardChange
            )
        }

        SectionLabel(stringResource(R.string.settings_look))
        val lookCount = 2 + if (supportsDynamicColor) 1 else 0
        Group {
            GroupRow(
                title = stringResource(R.string.settings_theme),
                icon = Icons.Rounded.DarkMode,
                below = {
                    SegmentedPills(themeOptions, themeMode, onThemeModeChange, Modifier.fillMaxWidth(), height = 48.dp, trackColor = track)
                }
            )
            ToggleRow(
                Icons.Rounded.Contrast,
                stringResource(R.string.settings_pure_black),
                stringResource(if (isDark) R.string.settings_pure_black_on else R.string.settings_pure_black_off),
                pureBlack && isDark,
                onPureBlackChange,
                enabled = isDark
            )
            if (supportsDynamicColor) {
                ToggleRow(
                    Icons.Rounded.Palette,
                    stringResource(R.string.settings_wallpaper),
                    stringResource(R.string.settings_wallpaper_sub),
                    dynamicColor,
                    onDynamicColorChange
                )
            }
        }

        SectionLabel(stringResource(R.string.settings_tv_apps))
        Group {
            NavRow(
                Icons.Rounded.Apps,
                stringResource(R.string.settings_add_shortcut),
                stringResource(R.string.settings_add_shortcut_sub),
                onAddApp
            )
            NavRow(
                Icons.Rounded.ImportContacts,
                stringResource(R.string.settings_tv_input),
                stringResource(R.string.settings_tv_input_sub),
                onTvInput
            )
            NavRow(
                Icons.Rounded.Tv,
                stringResource(R.string.settings_switch_tv),
                stringResource(R.string.settings_switch_tv_sub),
                onSwitchTv
            )
            NavRow(
                Icons.Rounded.Link,
                stringResource(R.string.settings_pair_again),
                stringResource(R.string.settings_pair_again_sub),
                onRePair
            )
        }

        SectionLabel(stringResource(R.string.settings_schedule))
        Group {
            ToggleRow(
                Icons.Rounded.PowerSettingsNew,
                stringResource(R.string.settings_turn_off),
                stringResource(
                    if (hasTv) R.string.settings_turn_off_sub_on else R.string.settings_turn_off_sub_off
                ),
                powerOffEnabled && hasTv,
                onPowerOffEnabledChange,
                enabled = hasTv
            )
            NavRow(
                Icons.Rounded.Schedule,
                stringResource(R.string.settings_power_off_time),
                stringResource(
                    R.string.settings_power_off_time_sub,
                    PowerOffSchedule.formatMinuteOfDay(powerOffMinute)
                ),
                onClick = { showPowerOffTimePicker = true }
            )
        }

        SectionLabel(stringResource(R.string.settings_about))
        Group {
            NavRow(
                Icons.AutoMirrored.Rounded.HelpOutline,
                stringResource(R.string.settings_quick_tour),
                stringResource(R.string.settings_quick_tour_sub),
                onTutorial
            )
            ToggleRow(
                Icons.Rounded.Refresh,
                stringResource(R.string.settings_check_auto),
                stringResource(R.string.settings_check_auto_sub),
                autoUpdateCheck,
                onAutoUpdateCheckChange
            )
            NavRow(
                Icons.Rounded.SystemUpdate,
                stringResource(R.string.settings_check_updates),
                stringResource(R.string.settings_version, versionName),
                onCheckUpdate
            )
        }
    }

    if (showPowerOffTimePicker) {
        PowerOffTimePickerDialog(
            initialMinuteOfDay = powerOffMinute,
            onConfirm = {
                onPowerOffMinuteChange(it)
                showPowerOffTimePicker = false
            },
            onDismiss = { showPowerOffTimePicker = false }
        )
    }
}

@Composable
private fun ToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {
    GroupRow(
        title = title,
        subtitle = subtitle,
        icon = icon,
        toggleState = checked,
        enabled = enabled,
        onClick = { onChange(!checked) },
        trailing = { SquareToggle(checked = checked && enabled, enabled = enabled) }
    )
}

/**
 * The switch, squared: a 46x26 cell with an 18dp block that slides. Checked uses the ink block
 * (not the live green); the off state keeps a visible 3:1 boundary so it never disappears.
 */
@Composable
private fun SquareToggle(checked: Boolean, enabled: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val offset by animateDpAsState(
        targetValue = if (checked) 26.dp else 2.dp,
        animationSpec = Motion.fastSpatial(),
        label = "toggleX"
    )
    val borderColor = when {
        !enabled -> scheme.outline
        checked -> scheme.onSurface
        else -> scheme.onSurfaceVariant
    }
    val thumbColor = when {
        !enabled -> scheme.outline
        checked -> scheme.surfaceContainerLow
        else -> scheme.onSurfaceVariant
    }
    Box(
        modifier = Modifier
            .size(width = 46.dp, height = 26.dp)
            .background(if (checked && enabled) scheme.onSurface else Color.Transparent)
            .border(1.5.dp, borderColor),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .padding(start = offset)
                .size(18.dp)
                .background(thumbColor)
        )
    }
}

@Composable
private fun NavRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    GroupRow(
        title = title,
        subtitle = subtitle,
        icon = icon,
        onClick = onClick,
        trailing = {
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
    )
}
