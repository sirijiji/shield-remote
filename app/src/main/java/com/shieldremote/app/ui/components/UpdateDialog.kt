package com.shieldremote.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.shieldremote.app.R
import com.shieldremote.app.update.AppUpdateInfo

@Composable
fun UpdateDialog(
    updateInfo: AppUpdateInfo,
    currentVersion: String,
    onDownload: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    RemoteSheet(
        title = stringResource(R.string.update_available),
        subtitle = stringResource(R.string.update_version_sub, updateInfo.latestVersion, currentVersion),
        onDismiss = onDismiss
    ) {
        if (updateInfo.releaseNotes.isNotBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .background(scheme.surfaceContainerHigh)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                MarkdownText(updateInfo.releaseNotes)
            }
            Spacer(Modifier.height(20.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            ExpressiveButton(stringResource(R.string.later), onDismiss, tone = ButtonTone.Tonal, modifier = Modifier.weight(1f))
            ExpressiveButton(
                text = stringResource(R.string.download),
                icon = Icons.Rounded.Download,
                onClick = { onDownload(updateInfo.apkDownloadUrl ?: updateInfo.releaseUrl) },
                modifier = Modifier.weight(1.4f)
            )
        }
    }
}
