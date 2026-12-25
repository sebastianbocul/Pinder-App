package com.pinder.app.tags

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.pinder.app.R

private const val MAX_NAME_LENGTH = 15
const val ANY_DISTANCE = "100000"


/** Not allowed in the keys of the database. */
private const val WRONG_CHARACTERS = ".#$[]/"

/**
 * @param tag the edited tag, or null for a new one
 * @param suggestedName a name for the new tag
 * @param otherNames names of my other tags, which cannot be used again
 */
@Composable
fun EditTagDialog(tag: TagsObject?, suggestedName: String, otherNames: Set<String>, onSave: (TagsObject) -> Unit, onClose: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(tag?.tagName ?: suggestedName) }
    var preferences by rememberSaveable { mutableStateOf(tag?.let { Preferences.from(it) } ?: Preferences()) }
    var triedToSave by rememberSaveable { mutableStateOf(false) }

    val finalName = name.trim().removePrefix("#").lowercase()
    // Somebody who has just opened the window does not need to see that the name is empty
    val error = findError(finalName, otherNames).takeIf { triedToSave || finalName.isNotEmpty() }
    AlertDialog(
            onDismissRequest = onClose,
            properties = DialogProperties(dismissOnClickOutside = false),
            title = { Text(stringResource(if (tag == null) R.string.tag_new else R.string.tag_edit)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(value = name, onValueChange = { name = it.take(MAX_NAME_LENGTH) }, singleLine = true,
                            label = { Text(stringResource(R.string.tag_name)) }, prefix = { Text("#") },
                            isError = error != null, supportingText = error?.let { { Text(stringResource(it)) } },
                            modifier = Modifier.fillMaxWidth())
                    PreferencesFields(preferences) { preferences = it }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    triedToSave = true
                    if (findError(finalName, otherNames) == null) {
                        onSave(preferences.toTag(finalName))
                    }
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) } })
}

@StringRes
private fun findError(name: String, otherNames: Set<String>) = when {
    name.isEmpty() -> R.string.tag_name_empty
    name.any { it in WRONG_CHARACTERS } -> R.string.tag_name_wrong
    name in otherNames -> R.string.tag_name_taken
    else -> null
}

@Composable
fun distanceText(distance: String) =
        if (distance == ANY_DISTANCE) stringResource(R.string.tags_any_distance) else stringResource(R.string.tags_distance, distance)

