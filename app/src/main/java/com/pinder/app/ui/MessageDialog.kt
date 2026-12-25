package com.pinder.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.pinder.app.R

/**
 * Asks for a message to the authors of the app. An empty one cannot be sent.
 *
 * @param option something else to choose, under the message
 */
@Composable
fun MessageDialog(title: String, hint: String, onClose: () -> Unit, option: @Composable () -> Unit = {}, onSend: (String) -> Unit) {
    var message by rememberSaveable { mutableStateOf("") }
    AlertDialog(onDismissRequest = onClose,
            title = { Text(title) },
            text = {
                Column {
                    OutlinedTextField(message, { message = it }, label = { Text(hint) }, minLines = 3)
                    option()
                }
            },
            confirmButton = { TextButton(onClick = { onSend(message) }, enabled = message.isNotBlank()) { Text(stringResource(R.string.chat_send)) } },
            dismissButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) } })
}

@Preview
@Composable
private fun MessagePreview() = PinderTheme { MessageDialog("Report Adam?", "What happened?", onClose = {}, onSend = {}) }
