package com.pinder.app.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.tags.Preferences
import com.pinder.app.ui.BirthDateDialog
import com.pinder.app.ui.PinderTheme
import com.pinder.app.ui.ScreenWithBack
import com.pinder.app.ui.look.LookButton
import com.pinder.app.ui.look.lookFieldColors

/** Saved in the database, so they are the same in every language. */
private val GENDERS = listOf("Male", "Female")

/** For signing in with email later. */
data class NewAccount(val email: String, val password: String)

/**
 * @param withEmail whether an account has to be created too; after signing in with a phone number,
 * Google or Facebook it exists already
 * @param error why the last attempt failed, or null
 */
@Composable
fun RegistrationScreen(withEmail: Boolean, suggestedName: String, isSending: Boolean, error: String?,
                       onRegister: (NewUser, NewAccount?) -> Unit, onBack: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(suggestedName) }
    var birthDate by rememberSaveable { mutableStateOf("") }
    var gender by rememberSaveable { mutableStateOf<String?>(null) }
    var lookingFor by rememberSaveable { mutableStateOf<String?>(null) }
    var email by rememberSaveable { mutableStateOf("") }
    // Not saved, so that the system does not keep them
    var password by remember { mutableStateOf("") }
    var repeatedPassword by remember { mutableStateOf("") }
    var isChoosingDate by rememberSaveable { mutableStateOf(false) }
    var formError by rememberSaveable { mutableStateOf<String?>(null) }

    fun register() {
        formError = RegistrationForm.getProfileError(name, gender, lookingFor, birthDate)
                ?: if (withEmail) RegistrationForm.getAccountError(email.trim(), password, repeatedPassword) else null
        if (formError == null) {
            onRegister(NewUser(name.trim(), gender!!, lookingFor!!, birthDate), if (withEmail) NewAccount(email.trim(), password) else null)
        }
    }
    ScreenWithBack(stringResource(R.string.registration), onBack) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 8.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text(stringResource(R.string.registration_name)) }, singleLine = true, colors = lookFieldColors(),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words), modifier = Modifier.fillMaxWidth())
            OutlinedCard(onClick = { isChoosingDate = true }, modifier = Modifier.fillMaxWidth()) {
                Text(birthDate.ifEmpty { stringResource(R.string.settings_birth_date) }, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(16.dp))
            }
            Choice(stringResource(R.string.registration_gender), GENDERS, gender) { gender = it }
            Choice(stringResource(R.string.tag_looking_for), Preferences.GENDERS, lookingFor) { lookingFor = it }
            if (withEmail) {
                EmailField(email) { email = it }
                PasswordField(password, stringResource(R.string.login_password), ContentType.NewPassword) { password = it }
                PasswordField(repeatedPassword, stringResource(R.string.registration_repeat_password), ContentType.NewPassword) { repeatedPassword = it }
            }
            val shownError = formError ?: error
            if (shownError != null) Text(shownError, color = MaterialTheme.colorScheme.error)
            LookButton(onClick = ::register, enabled = !isSending, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.registration_register)) }
        }
    }
    if (isChoosingDate) {
        BirthDateDialog(birthDate, onClose = { isChoosingDate = false }) {
            isChoosingDate = false
            birthDate = it
        }
    }
}

/** The label is also a test tag, because the same option can be in two rows. */
@Composable
private fun Choice(label: String, options: List<String>, chosen: String?, onChoose: (String) -> Unit) = Column {
    Text(label, style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.selectableGroup().testTag(label)) {
        for (option in options) FilterChip(selected = chosen == option, onClick = { onChoose(option) }, label = { Text(option) })
    }
}

@Preview
@Composable
private fun RegistrationPreview() = PinderTheme { RegistrationScreen(true, "Ania", false, null, { _, _ -> }, {}) }
