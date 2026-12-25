package com.pinder.app.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.common.Resource.Status
import com.pinder.app.login.PasswordField
import com.pinder.app.ui.BirthDateDialog
import com.pinder.app.ui.Document
import com.pinder.app.ui.DocumentDialog
import com.pinder.app.ui.MessageDialog
import com.pinder.app.ui.PinderTheme
import com.pinder.app.ui.ScreenWithBack
import com.pinder.app.ui.look.LookPanel

/** @param onShowMyLocation without it there is no switch for the map */
class SettingsActions(
        val onBirthDate: (String) -> Unit = {},
        val onShowMyLocation: ((Boolean) -> Unit)? = null,
        val onSortByDistance: (Boolean) -> Unit = {},
        val onOpenLooks: () -> Unit = {},
        val onAppearance: (Appearance) -> Unit = {},
        val onNotifications: () -> Unit = {},
        val onOpenBlocked: () -> Unit = {},
        val onReport: (message: String) -> Unit = {},
        val onSignOut: () -> Unit = {},
        val onDeleteAccount: (password: String?) -> Unit = {},
        val onCloseDeletionError: () -> Unit = {},
        val onRestartMatches: () -> Unit = {},
        val onMoveLocations: () -> Unit = {})

/**
 * @param isDebug shows buttons for testing, and hides deleting so that it is not tapped by accident
 */
@Composable
fun SettingsScreen(state: SettingsUiState, version: String, isDebug: Boolean, actions: SettingsActions, onBack: () -> Unit,
                   areNotificationsOn: Boolean = true) {
    val (account, look, appearance, accountDeletion) = state
    var isChoosingDate by rememberSaveable { mutableStateOf(false) }
    var isChoosingAppearance by rememberSaveable { mutableStateOf(false) }
    var isDeleting by rememberSaveable { mutableStateOf(false) }
    var isReporting by rememberSaveable { mutableStateOf(false) }
    var document by rememberSaveable { mutableStateOf<Document?>(null) }
    ScreenWithBack(stringResource(R.string.settings), onBack) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
            // Signing out works also before they are loaded
            if (account != null) Section(stringResource(R.string.settings_you)) {
                Item(stringResource(R.string.settings_birth_date), account.birthDate) { isChoosingDate = true }
                if (actions.onShowMyLocation != null) SwitchItem(stringResource(R.string.settings_show_location), stringResource(R.string.settings_show_location_details),
                        account.showMyLocation, actions.onShowMyLocation)
                SwitchItem(stringResource(R.string.settings_sort), stringResource(R.string.settings_sort_details),
                        account.sortByDistance, actions.onSortByDistance)
            }
            Section(stringResource(R.string.settings_app)) {
                Item(stringResource(R.string.settings_look), stringResource(look.title), onClick = actions.onOpenLooks)
                Item(stringResource(R.string.settings_appearance), stringResource(appearance.title)) { isChoosingAppearance = true }
                Item(stringResource(R.string.settings_notifications), stringResource(if (areNotificationsOn) R.string.settings_on else R.string.settings_off), onClick = actions.onNotifications)
                Item(stringResource(R.string.settings_report)) { isReporting = true }
                Item(stringResource(R.string.settings_privacy)) { document = Document.PRIVACY }
                Item(stringResource(R.string.settings_terms)) { document = Document.TERMS }
                Item(stringResource(R.string.settings_licences)) { document = Document.LICENCES }
            }
            Section(stringResource(R.string.settings_account)) {
                Item(stringResource(R.string.blocked), onClick = actions.onOpenBlocked)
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
        if (accountDeletion?.status == Status.LOADING) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    }
    if (isChoosingDate && account != null) {
        BirthDateDialog(account.birthDate, onClose = { isChoosingDate = false }) {
            isChoosingDate = false
            if (it != account.birthDate) actions.onBirthDate(it)
        }
    }
    if (isChoosingAppearance) {
        AppearanceDialog(appearance, onClose = { isChoosingAppearance = false }) {
            isChoosingAppearance = false
            if (it != appearance) actions.onAppearance(it)
        }
    }
    if (isReporting) {
        MessageDialog(stringResource(R.string.settings_report), stringResource(R.string.settings_report_hint), onClose = { isReporting = false }) {
            isReporting = false
            actions.onReport(it)
        }
    }
    document?.let { DocumentDialog(it, onClose = { document = null }) }
    if (isDeleting) {
        DeletionDialog(state.hasPassword, onClose = { isDeleting = false }) {
            isDeleting = false
            actions.onDeleteAccount(it)
        }
    }
    if (accountDeletion?.status == Status.ERROR) {
        AlertDialog(onDismissRequest = actions.onCloseDeletionError,
                title = { Text(stringResource(R.string.settings_not_deleted)) },
                text = { Text(accountDeletion.message.orEmpty()) },
                confirmButton = { TextButton(onClick = actions.onCloseDeletionError) { Text(stringResource(R.string.ok)) } })
    }
}

/** @param onDelete gets the password, if there is one */
@Composable
private fun DeletionDialog(hasPassword: Boolean, onClose: () -> Unit, onDelete: (String?) -> Unit) {
    // Not saved, so that the system does not keep it
    var password by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = onClose,
            title = { Text(stringResource(R.string.settings_delete_question)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(stringResource(R.string.settings_delete_details))
                    if (hasPassword) PasswordField(password, stringResource(R.string.settings_delete_password), ContentType.Password) { password = it }
                }
            },
            confirmButton = {
                TextButton(onClick = { onDelete(password.takeIf { hasPassword }) }, enabled = !hasPassword || password.isNotEmpty()) {
                    Text(stringResource(R.string.profile_delete_photo))
                }
            },
            dismissButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) } })
}

@Composable
private fun AppearanceDialog(current: Appearance, onClose: () -> Unit, onChoose: (Appearance) -> Unit) =
        AlertDialog(onDismissRequest = onClose,
                title = { Text(stringResource(R.string.settings_appearance)) },
                text = {
                    Column(Modifier.selectableGroup()) {
                        for (appearance in Appearance.entries) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    modifier = Modifier.fillMaxWidth().selectable(appearance == current, role = Role.RadioButton) { onChoose(appearance) }
                                            .padding(vertical = 14.dp)) {
                                // The whole row reacts to taps
                                RadioButton(selected = appearance == current, onClick = null)
                                Text(stringResource(appearance.title), style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) } })

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 16.dp, bottom = 8.dp))
    LookPanel(Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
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
    SettingsScreen(SettingsUiState(AccountSettings("14/05/1997", true, false)), "1.7", false, SettingsActions(), {})
}
