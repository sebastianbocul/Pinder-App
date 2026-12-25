package com.pinder.app.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.models.NewUser
import com.pinder.app.ui.BirthDateDialog
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.util.RegistrationForm

/** Saved in the database, so they are the same in every language. */
private val GENDERS = listOf("Male", "Female")

/** For signing in with email later. */
data class NewAccount(val email: String, val password: String)

/**
 * @param withEmail whether an account has to be created too; after signing in with a phone number,
 * Google or Facebook it exists already
 * @param error why the last attempt failed, or null
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(withEmail: Boolean, suggestedName: String, isSending: Boolean, error: String?,
                       onRegister: (NewUser, NewAccount?) -> Unit, onBack: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(suggestedName) }
    var birthDate by rememberSaveable { mutableStateOf("") }
    var gender by rememberSaveable { mutableStateOf<String?>(null) }
    var email by rememberSaveable { mutableStateOf("") }
    // Not saved, so that the system does not keep them
    var password by remember { mutableStateOf("") }
    var repeatedPassword by remember { mutableStateOf("") }
    var isChoosingDate by rememberSaveable { mutableStateOf(false) }
    var formError by rememberSaveable { mutableStateOf<String?>(null) }

    fun register() {
        formError = RegistrationForm.getProfileError(name, gender, birthDate)
                ?: if (withEmail) RegistrationForm.getAccountError(email.trim(), password, repeatedPassword) else null
        if (formError == null) {
            onRegister(NewUser(name.trim(), gender!!, birthDate), if (withEmail) NewAccount(email.trim(), password) else null)
        }
    }
    Scaffold(topBar = {
        TopAppBar(title = { Text(stringResource(R.string.registration)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                navigationIcon = { IconButton(onClick = onBack) { Icon(painterResource(R.drawable.ic_back_arrow), stringResource(R.string.back)) } })
    }) { padding ->
        Column(verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 8.dp)) {
            OutlinedTextField(name, { name = it }, label = { Text(stringResource(R.string.registration_name)) }, singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words), modifier = Modifier.fillMaxWidth())
            OutlinedCard(onClick = { isChoosingDate = true }, modifier = Modifier.fillMaxWidth()) {
                Text(birthDate.ifEmpty { stringResource(R.string.settings_birth_date) }, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(16.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (option in GENDERS) FilterChip(selected = gender == option, onClick = { gender = option }, label = { Text(option) })
            }
            if (withEmail) {
                EmailField(email) { email = it }
                PasswordField(password, stringResource(R.string.login_password), ContentType.NewPassword) { password = it }
                PasswordField(repeatedPassword, stringResource(R.string.registration_repeat_password), ContentType.NewPassword) { repeatedPassword = it }
            }
            val shownError = formError ?: error
            if (shownError != null) Text(shownError, color = MaterialTheme.colorScheme.error)
            Button(onClick = ::register, enabled = !isSending, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.registration_register)) }
        }
    }
    if (isChoosingDate) {
        BirthDateDialog(birthDate, onClose = { isChoosingDate = false }) {
            isChoosingDate = false
            birthDate = it
        }
    }
}

@Preview
@Composable
private fun RegistrationPreview() = PinderTheme { RegistrationScreen(true, "Ania", false, null, { _, _ -> }, {}) }
