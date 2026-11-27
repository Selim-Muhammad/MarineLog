package com.selim.marinelog.ui.journal.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.selim.marinelog.R
import com.selim.marinelog.model.Sighting

@Composable
internal fun DeleteConfirmDialog(
    sighting: Sighting,
    observedAtText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                painter = painterResource(R.drawable.ic_delete),
                contentDescription = null,
            )
        },
        title = {
            Text(stringResource(R.string.dialog_delete_title))
        },
        text = {
            Text(
                stringResource(
                    R.string.dialog_delete_message,
                    sighting.speciesName,
                    observedAtText
                )
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(R.string.delete),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}