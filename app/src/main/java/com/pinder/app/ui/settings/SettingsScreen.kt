package com.pinder.app.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.util.BirthDate
import com.pinder.app.util.Resource
import com.pinder.app.util.Resource.Status
import com.pinder.app.viewmodels.SettingsState
import java.util.Calendar

class SettingsActions(
        val onBirthDate: (String) -> Unit = {},
        val onShowMyLocation: (Boolean) -> Unit = {},
        val onSortByDistance: (Boolean) -> Unit = {},
        val onReport: () -> Unit = {},
        val onPrivacy: () -> Unit = {},
        val onTerms: () -> Unit = {},
        val onLicences: () -> Unit = {},
        val onSignOut: () -> Unit = {},
        val onDeleteAccount: () -> Unit = {},
        val onCloseDeletionError: () -> Unit = {},
        val onRestartMatches: () -> Unit = {},
        val onMoveLocations: () -> Unit = {})

/**
 * @param state null until the settings are loaded; signing out works without them
 * @param isDebug shows buttons for testing, and hides deleting so that it is not tapped by accident
 */
@Composable
fun SettingsScreen(state: SettingsState?, accountDeletion: Resource<Boolean>?, version: String, isDebug: Boolean, actions: SettingsActions) {
    var isChoosingDate by rememberSaveable { mutableStateOf(false) }
    var isDeleting by rememberSaveable { mutableStateOf(false) }
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
            if (state != null) Section(stringResource(R.string.settings_you)) {
                Item(stringResource(R.string.settings_birth_date), state.birthDate) { isChoosingDate = true }
                SwitchItem(stringResource(R.string.settings_show_location), stringResource(R.string.settings_show_location_details),
                        state.showMyLocation, actions.onShowMyLocation)
                SwitchItem(stringResource(R.string.settings_sort), stringResource(R.string.settings_sort_details),
                        state.sortByDistance, actions.onSortByDistance)
            }
            Section(stringResource(R.string.settings_app)) {
                Item(stringResource(R.string.settings_report), onClick = actions.onReport)
                Item(stringResource(R.string.settings_privacy), onClick = actions.onPrivacy)
                Item(stringResource(R.string.settings_terms), onClick = actions.onTerms)
                Item(stringResource(R.string.settings_licences), onClick = actions.onLicences)
            }
            Section(stringResource(R.string.settings_account)) {
                Item(stringResource(R.string.settings_sign_out), onClick = actions.onSignOut)
                if (!isDebug) Item(stringResource(R.string.settings_delete), color = MaterialTheme.colorScheme.error) { isDeleting = true }
            }
            if (isDebug) Section(stringResource(R.string.settings_testing)) {
                Item(stringResource(R.string.settings_restart_matches), onClick = actions.onRestartMatches)
                Item(stringResource(R.string.settings_move_locations), onClick = actions.onMoveLocations)
            }
            Text(stringResource(R.string.settings_version, version), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.CenterHorizontally).padding(8.dp))
        }
        if (accountDeletion?.status == Status.LOADING) Box(contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    }
    if (isChoosingDate && state != null) {
        BirthDateDialog(state.birthDate, onClose = { isChoosingDate = false }) {
            isChoosingDate = false
            if (it != state.birthDate) actions.onBirthDate(it)
        }
    }
    if (isDeleting) {
        AlertDialog(onDismissRequest = { isDeleting = false },
                title = { Text(stringResource(R.string.settings_delete_question)) },
                text = { Text(stringResource(R.string.settings_delete_details)) },
                confirmButton = {
                    TextButton(onClick = {
                        isDeleting = false
                        actions.onDeleteAccount()
                    }) { Text(stringResource(R.string.profile_delete_photo)) }
                },
                dismissButton = { TextButton(onClick = { isDeleting = false }) { Text(stringResource(R.string.cancel)) } })
    }
    if (accountDeletion?.status == Status.ERROR) {
        AlertDialog(onDismissRequest = actions.onCloseDeletionError,
                title = { Text(stringResource(R.string.settings_not_deleted)) },
                text = { Text(accountDeletion.message.orEmpty()) },
                confirmButton = { TextButton(onClick = actions.onCloseDeletionError) { Text(stringResource(R.string.ok)) } })
    }
}

/** Allows only adults. The date can be written, or chosen in a calendar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BirthDateDialog(date: String, onClose: () -> Unit, onSave: (String) -> Unit) {
    val latest = remember { BirthDate.latestAllowed() }
    val years = BirthDate.FIRST_YEAR..Calendar.getInstance().get(Calendar.YEAR)
    val picker = rememberDatePickerState(
            initialSelectedDateMillis = BirthDate.toMillis(date),
            yearRange = years,
            initialDisplayMode = DisplayMode.Input,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= latest
            })
    // The saved date may come from before the age was checked
    val chosen = picker.selectedDateMillis?.takeIf { it <= latest }
    DatePickerDialog(onDismissRequest = onClose,
            confirmButton = {
                TextButton(onClick = { chosen?.let { onSave(BirthDate.toText(it)) } }, enabled = chosen != null) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) } }) { DatePicker(picker) }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 16.dp, bottom = 8.dp))
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
        Column(content = content)
    }
}

@Composable
private fun Item(title: String, details: String? = null, color: Color = Color.Unspecified, onClick: () -> Unit) =
        Column(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp)) { Texts(title, details, color) }

@Composable
private fun SwitchItem(title: String, details: String, isOn: Boolean, onChange: (Boolean) -> Unit) =
        Row(verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.toggleable(isOn, role = Role.Switch, onValueChange = onChange).padding(horizontal = 16.dp, vertical = 10.dp)) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) { Texts(title, details, Color.Unspecified) }
            // The whole row reacts to taps
            Switch(checked = isOn, onCheckedChange = null)
        }

@Composable
private fun Texts(title: String, details: String?, color: Color) {
    Text(title, style = MaterialTheme.typography.bodyLarge, color = color)
    if (details != null) Text(details, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Preview
@Composable
private fun SettingsPreview() = PinderTheme {
    SettingsScreen(SettingsState("14/05/1997", true, false), null, "1.7", false, SettingsActions())
}
