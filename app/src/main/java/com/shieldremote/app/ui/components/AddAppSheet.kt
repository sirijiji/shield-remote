package com.shieldremote.app.ui.components

import com.shieldremote.app.R
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shieldremote.app.apps.AppPreset
import com.shieldremote.app.apps.AppPresets
import com.shieldremote.app.apps.AppShortcut
import java.util.UUID

/**
 * Add an app (pick a preset or fill in a custom one), or edit an existing shortcut when
 * [editing] is non-null.
 */
@Composable
fun AddAppSheet(
    editing: AppShortcut?,
    existing: List<AppShortcut>,
    onAddPreset: (AppPreset) -> Unit,
    onSave: (AppShortcut) -> Unit,
    onDismiss: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme

    var name by rememberSaveable { mutableStateOf(editing?.name ?: "") }
    var target by rememberSaveable { mutableStateOf(editing?.launchTarget ?: "") }
    var showError by rememberSaveable { mutableStateOf(false) }

    val canSave = name.isNotBlank() && target.isNotBlank()

    RemoteSheet(
        title = stringResource(if (editing == null) R.string.add_app_title else R.string.edit_shortcut_title),
        subtitle = if (editing == null) stringResource(R.string.add_app_subtitle) else null,
        onDismiss = onDismiss
    ) {
        if (editing == null) {
            AppPresets.all.chunked(4).forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { preset ->
                        val added = existing.any { it.presetId == preset.id }
                        PresetTile(
                            preset = preset,
                            added = added,
                            onClick = { if (!added) onAddPreset(preset) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            SectionLabel(stringResource(R.string.something_else))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.extraSmall)
                .background(scheme.surfaceContainerHigh)
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AppTileIcon(name = name.ifBlank { "?" }, size = 56.dp, presetId = editing?.presetId)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(20); showError = false },
                    singleLine = true,
                    label = { Text(stringResource(R.string.field_name)) },
                    isError = showError && name.isBlank(),
                    supportingText = if (showError && name.isBlank()) {
                        {
                            Text(
                                text = stringResource(R.string.name_required),
                                color = scheme.onErrorContainer,
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                            )
                        }
                    } else null,
                    shape = MaterialTheme.shapes.extraSmall,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = target,
                onValueChange = { target = it.trim(); showError = false },
                singleLine = true,
                label = { Text(stringResource(R.string.field_package_or_link)) },
                isError = showError && target.isBlank(),
                supportingText = {
                    if (showError && target.isBlank()) {
                        Text(
                            text = stringResource(R.string.target_required),
                            color = scheme.onErrorContainer,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        )
                    } else {
                        Text(stringResource(R.string.package_or_link_hint))
                    }
                },
                shape = MaterialTheme.shapes.extraSmall,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(16.dp))
        ExpressiveButton(
            text = stringResource(if (editing == null) R.string.add_shortcut else R.string.save),
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (!canSave) {
                    showError = true
                } else {
                    onSave(
                        AppShortcut(
                            id = editing?.id ?: UUID.randomUUID().toString(),
                            name = name.trim(),
                            launchTarget = target.trim(),
                            presetId = editing?.presetId
                        )
                    )
                }
            }
        )
    }
}

@Composable
private fun PresetTile(preset: AppPreset, added: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.extraSmall)
            .background(scheme.surfaceContainerHigh)
            .clickable(
                enabled = !added,
                role = Role.Button,
                onClickLabel = stringResource(R.string.add_preset_label, preset.name),
                onClick = onClick
            )
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            AppTileIcon(preset.name, size = 48.dp, presetId = preset.id)
            if (added) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(MaterialTheme.shapes.extraSmall)
                        .background(Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = stringResource(R.string.already_added),
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
        Text(
            text = preset.name,
            color = if (added) scheme.onSurfaceVariant else scheme.onSurface,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
