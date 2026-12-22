package com.shieldremote.app.ui.components

import com.shieldremote.app.schedule.PowerOffSchedule
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.Color
import com.shieldremote.app.ui.theme.Motion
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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.shieldremote.app.ui.ControlMode
import com.shieldremote.app.ui.ThemeMode
import com.shieldremote.app.ui.theme.supportsDynamicColor

private val ThemeOptions = listOf(
    SegmentOption(ThemeMode.SYSTEM, "System"),
    SegmentOption(ThemeMode.LIGHT, "Light"),
    SegmentOption(ThemeMode.DARK, "Dark")
)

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

    RemoteSheet(title = "Settings", onDismiss = onDismiss) {
        Group {
            GroupRow(
                index = 0, count = 4,
                title = "Control style",
                subtitle = "How you move around the TV",
                icon = Icons.Rounded.Gamepad,
                below = {
                    ModeSwitch(controlMode, onControlModeChange, Modifier.fillMaxWidth(), trackColor = track)
                }
            )
            ToggleRow(1, 4, Icons.Rounded.Vibration, "Haptic feedback", "A light tick on every press", hapticsEnabled, onHapticsChange)
            ToggleRow(2, 4, Icons.AutoMirrored.Rounded.VolumeUp, "Phone volume buttons", "Change the TV volume, not the phone's", volumeKeysControlTv, onVolumeKeysChange)
            ToggleRow(3, 4, Icons.Rounded.Keyboard, "Keyboard pops up", "Opens when the TV asks for text, like search or a code", autoKeyboard, onAutoKeyboardChange)
        }

        SectionLabel("Look")
        val lookCount = 2 + if (supportsDynamicColor) 1 else 0
        Group {
            GroupRow(
                index = 0, count = lookCount,
                title = "Theme",
                icon = Icons.Rounded.DarkMode,
                below = {
                    SegmentedPills(ThemeOptions, themeMode, onThemeModeChange, Modifier.fillMaxWidth(), height = 48.dp, trackColor = track)
                }
            )
            ToggleRow(
                1, lookCount, Icons.Rounded.Contrast, "Pure black",
                if (isDark) "True black background for OLED screens" else "Only applies to the dark theme",
                pureBlack && isDark, onPureBlackChange, enabled = isDark
            )
            if (supportsDynamicColor) {
                ToggleRow(2, lookCount, Icons.Rounded.Palette, "Wallpaper colours", "Match the colours of your phone", dynamicColor, onDynamicColorChange)
            }
        }

        SectionLabel("TV and apps")
        Group {
            NavRow(0, 4, Icons.Rounded.Apps, "Add an app shortcut", "Press and hold a shortcut to edit, move or remove it", onAddApp)
            NavRow(1, 4, Icons.Rounded.ImportContacts, "TV input", "Cycle the TV through its HDMI and other sources", onTvInput)
            NavRow(2, 4, Icons.Rounded.Tv, "Switch TV", "Scan your Wi-Fi or connect by IP address", onSwitchTv)
            NavRow(3, 4, Icons.Rounded.Link, "Pair again", "Fixes a remote that stopped connecting", onRePair)
        }

        SectionLabel("Schedule")
        Group {
            ToggleRow(
                0, 2, Icons.Rounded.PowerSettingsNew, "Turn off at a set time",
                if (hasTv) "Power off the selected TV at the time below, every day"
                else "Select a TV first, then turn this on",
                powerOffEnabled && hasTv, onPowerOffEnabledChange, enabled = hasTv
            )
            NavRow(
                1, 2, Icons.Rounded.Schedule, "Power-off time",
                "Every day at ${PowerOffSchedule.formatMinuteOfDay(powerOffMinute)}",
                onClick = { showPowerOffTimePicker = true }
            )
        }

        SectionLabel("About")
        Group {
            NavRow(0, 3, Icons.AutoMirrored.Rounded.HelpOutline, "Quick tour", "Gestures and tips", onTutorial)
            ToggleRow(
                1, 3, Icons.Rounded.Refresh, "Check automatically",
                "Look for a newer version when the app starts",
                autoUpdateCheck, onAutoUpdateCheckChange
            )
            NavRow(2, 3, Icons.Rounded.SystemUpdate, "Check for updates", "Version $versionName", onCheckUpdate)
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
    index: Int,
    count: Int,
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {
    GroupRow(
        index = index, count = count,
        title = title, subtitle = subtitle, icon = icon,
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
private fun NavRow(index: Int, count: Int, icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    GroupRow(
        index = index, count = count,
        title = title, subtitle = subtitle, icon = icon,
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
