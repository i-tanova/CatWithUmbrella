package com.tacocat.catwithumbrella.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.tacocat.catwithumbrella.R
import com.tacocat.catwithumbrella.ui.theme.CatTheme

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

@PreviewLightDark
@Composable
private fun BackgroundLocationRationaleDialogPreview() {
    CatTheme { BackgroundLocationRationaleDialog(onContinue = {}, onDismiss = {}) }
}
