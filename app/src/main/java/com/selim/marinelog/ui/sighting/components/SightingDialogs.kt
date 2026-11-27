package com.selim.marinelog.ui.sighting.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.selim.marinelog.R

@Composable
internal fun DiscardChangesDialog(
    onDiscard: () -> Unit,
    onKeepEditing: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onKeepEditing,
        title = {
            Text(stringResource(R.string.dialog_discard_title))
        },
        text = {
            Text(stringResource(R.string.dialog_discard_message))
        },
        confirmButton = {
            TextButton(onClick = onDiscard) {
                Text(stringResource(R.string.action_discard))
            }
        },
        dismissButton = {
            TextButton(onClick = onKeepEditing) {
                Text(stringResource(R.string.action_keep_editing))
            }
        },
    )
}