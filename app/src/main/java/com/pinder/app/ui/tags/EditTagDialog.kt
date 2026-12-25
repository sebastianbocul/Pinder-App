package com.pinder.app.ui.tags

import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.pinder.app.R
import com.pinder.app.models.TagsObject
import kotlin.math.roundToInt

private const val MAX_NAME_LENGTH = 15
private const val MIN_AGE = 18f
private const val MAX_AGE = 99f

/** The end of the slider means any distance, which is saved as [ANY_DISTANCE]. */
private const val MAX_DISTANCE = 1000f
const val ANY_DISTANCE = "100000"

private val GENDERS = listOf("Male", "Female", "Any")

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
    var gender by rememberSaveable { mutableStateOf(tag?.gender ?: "Any") }
    var ageMin by rememberSaveable { mutableFloatStateOf(tag?.ageMin?.toFloatOrNull() ?: MIN_AGE) }
    var ageMax by rememberSaveable { mutableFloatStateOf(tag?.ageMax?.toFloatOrNull() ?: MAX_AGE) }
    var distance by rememberSaveable { mutableFloatStateOf((tag?.distance?.toFloatOrNull() ?: MAX_DISTANCE).coerceAtMost(MAX_DISTANCE)) }
    var triedToSave by rememberSaveable { mutableStateOf(false) }

    val finalName = name.trim().removePrefix("#").lowercase()
    val savedDistance = if (distance.roundToInt() >= MAX_DISTANCE) ANY_DISTANCE else distance.roundToInt().toString()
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
                    Label(stringResource(R.string.tag_looking_for))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        for (option in GENDERS) FilterChip(selected = option == gender, onClick = { gender = option }, label = { Text(option) })
                    }
                    val age = stringResource(R.string.tag_age, ageMin.roundToInt(), ageMax.roundToInt())
                    Label(age)
                    RangeSlider(value = ageMin..ageMax, valueRange = MIN_AGE..MAX_AGE, onValueChange = {
                        ageMin = it.start
                        ageMax = it.endInclusive
                    }, modifier = Modifier.semantics { contentDescription = age })
                    val distanceText = stringResource(R.string.tag_distance, distanceText(savedDistance))
                    Label(distanceText)
                    Slider(value = distance, valueRange = 1f..MAX_DISTANCE, onValueChange = { distance = it },
                            modifier = Modifier.semantics { contentDescription = distanceText })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    triedToSave = true
                    if (findError(finalName, otherNames) == null) {
                        onSave(TagsObject(finalName, gender, "${ageMin.roundToInt()}", "${ageMax.roundToInt()}", savedDistance))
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

@Composable
private fun Label(text: String) = Text(text, style = MaterialTheme.typography.titleSmall)
