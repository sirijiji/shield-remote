package com.shieldremote.app.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.shieldremote.app.R

@Composable
fun TutorialSheet(onDismiss: () -> Unit) {
    RemoteSheet(
        title = stringResource(R.string.settings_quick_tour),
        subtitle = stringResource(R.string.tutorial_subtitle),
        onDismiss = onDismiss
    ) {
        Group {
            GroupRow(
                title = stringResource(R.string.tutorial_swipe_title),
                subtitle = stringResource(R.string.tutorial_swipe_sub),
                icon = Icons.Rounded.Swipe
            )
            GroupRow(
                title = stringResource(R.string.tutorial_buttons_title),
                subtitle = stringResource(R.string.tutorial_buttons_sub),
                icon = Icons.Rounded.Gamepad
            )
            GroupRow(
                title = stringResource(R.string.tutorial_apps_title),
                subtitle = stringResource(R.string.tutorial_apps_sub),
                icon = Icons.Rounded.Apps
            )
            GroupRow(
                title = stringResource(R.string.tutorial_type_title),
                subtitle = stringResource(R.string.tutorial_type_sub),
                icon = Icons.Rounded.Keyboard
            )
        }
        Spacer(Modifier.height(20.dp))
        ExpressiveButton(stringResource(R.string.got_it), onDismiss, modifier = Modifier.fillMaxWidth())
    }
}
