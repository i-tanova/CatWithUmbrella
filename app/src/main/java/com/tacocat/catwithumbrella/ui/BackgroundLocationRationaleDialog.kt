package com.tacocat.catwithumbrella.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.tacocat.catwithumbrella.R

@Composable
fun BackgroundLocationRationaleDialog(
    onContinue: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.background_location_title)) },
        text = { Text(stringResource(R.string.background_location_rationale)) },
        confirmButton = {
            TextButton(onClick = onContinue) {
                Text(stringResource(R.string.background_location_continue))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.background_location_not_now))
            }
        },
    )
}
