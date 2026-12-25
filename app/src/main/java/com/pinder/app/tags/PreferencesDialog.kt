package com.pinder.app.tags

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.ui.PinderTheme

/** Whom the cards should show. */
@Composable
fun PreferencesDialog(saved: Preferences, onSave: (Preferences) -> Unit, onClose: () -> Unit) {
    var changed by rememberSaveable { mutableStateOf(saved) }
    AlertDialog(onDismissRequest = onClose,
            title = { Text(stringResource(R.string.preferences)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                    PreferencesFields(changed) { changed = it }
                }
            },
            confirmButton = { TextButton(onClick = { onSave(changed) }) { Text(stringResource(R.string.save)) } },
            dismissButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) } })
}

@Preview
@Composable
private fun PreferencesPreview() = PinderTheme { PreferencesDialog(Preferences("Female", 25, 35, 50), {}, {}) }
