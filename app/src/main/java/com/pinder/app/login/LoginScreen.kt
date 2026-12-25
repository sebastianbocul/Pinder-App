package com.pinder.app.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.ui.Document
import com.pinder.app.ui.DocumentDialog
import com.pinder.app.ui.PinderTheme
import com.pinder.app.ui.look.Emblem
import com.pinder.app.ui.look.LookButton
import com.pinder.app.ui.look.LookOutlinedButton
import com.pinder.app.ui.look.LookScreen
import com.pinder.app.ui.look.LookTitle
import com.pinder.app.ui.look.lookFieldColors

enum class SignInMethod { EMAIL, FACEBOOK, GOOGLE, PHONE }

class LoginActions(
        val onEmail: (email: String, password: String) -> Unit = { _, _ -> },
        val onForgottenPassword: (email: String) -> Unit = {},
        val onRegister: () -> Unit = {},
        val onFacebook: () -> Unit = {},
        val onGoogle: () -> Unit = {},
        val onSendCode: (phoneNumber: String) -> Unit = {},
        val onCode: (code: String) -> Unit = {})

/**
 * @param inProgress the chosen way of signing in, or null when nothing happens
 * @param isCodeSent whether a message with a code was sent to the phone
 * @param openForm the form which is open at the start
 */
@Composable
fun LoginScreen(inProgress: SignInMethod?, isCodeSent: Boolean, openForm: SignInMethod?, actions: LoginActions) {
    var opened by rememberSaveable { mutableStateOf(openForm) }
    var document by rememberSaveable { mutableStateOf<Document?>(null) }
    fun open(form: SignInMethod) {
        opened = if (opened == form) null else form
    }
    LookScreen {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp)) {
            Emblem(112.dp)
            LookTitle(stringResource(R.string.login_logo), Modifier.padding(bottom = 20.dp), MaterialTheme.typography.displaySmall)
            MethodButton(SignInMethod.EMAIL, R.drawable.ic_login_mail, stringResource(R.string.login_with_email), inProgress) { open(SignInMethod.EMAIL) }
            Form(opened == SignInMethod.EMAIL) { EmailForm(inProgress == null, actions) }
            MethodButton(SignInMethod.FACEBOOK, R.drawable.ic_login_facebook_white, stringResource(R.string.login_with_facebook), inProgress, actions.onFacebook)
            MethodButton(SignInMethod.GOOGLE, R.drawable.ic_logo_google_white, stringResource(R.string.login_with_google), inProgress, actions.onGoogle)
            MethodButton(SignInMethod.PHONE, R.drawable.ic_login_phone, stringResource(R.string.login_with_phone), inProgress) { open(SignInMethod.PHONE) }
            Form(opened == SignInMethod.PHONE) { PhoneForm(inProgress == null, isCodeSent, actions) }
            Text(stringResource(R.string.login_accept), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp))
            FlowRow(horizontalArrangement = Arrangement.Center) {
                TextButton(onClick = { document = Document.TERMS }) { Text(stringResource(R.string.settings_terms)) }
                TextButton(onClick = { document = Document.PRIVACY }) { Text(stringResource(R.string.settings_privacy)) }
            }
        }
    }
    document?.let { DocumentDialog(it, onClose = { document = null }) }
}

@Composable
private fun MethodButton(method: SignInMethod, icon: Int, text: String, inProgress: SignInMethod?, onClick: () -> Unit) =
        LookOutlinedButton(onClick = onClick, enabled = inProgress == null, modifier = Modifier.fillMaxWidth()) {
            if (inProgress == method) CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp) else Icon(painterResource(icon), null, Modifier.size(24.dp))
            Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 12.dp))
        }

@Composable
private fun ColumnScope.Form(isOpen: Boolean, content: @Composable ColumnScope.() -> Unit) =
        AnimatedVisibility(isOpen) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
        }

@Composable
private fun EmailForm(isEnabled: Boolean, actions: LoginActions) {
    var email by rememberSaveable { mutableStateOf("") }
    // Not saved, so that the system does not keep it
    var password by remember { mutableStateOf("") }
    EmailField(email) { email = it }
    PasswordField(password, stringResource(R.string.login_password), ContentType.Password) { password = it }
    LookButton(onClick = { actions.onEmail(email.trim(), password) }, enabled = isEnabled && email.isNotBlank() && password.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.login_sign_in)) }
    // Needs the email, which is written above
    TextButton(onClick = { actions.onForgottenPassword(email.trim()) }, enabled = isEnabled && email.isNotBlank()) { Text(stringResource(R.string.login_reset)) }
    TextButton(onClick = actions.onRegister, enabled = isEnabled) { Text(stringResource(R.string.login_register)) }
}

@Composable
private fun PhoneForm(isEnabled: Boolean, isCodeSent: Boolean, actions: LoginActions) {
    var number by rememberSaveable { mutableStateOf("") }
    var code by rememberSaveable { mutableStateOf("") }
    OutlinedTextField(number, { number = it }, label = { Text(stringResource(R.string.login_phone)) }, singleLine = true, colors = lookFieldColors(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth().semantics { contentType = ContentType.PhoneNumber })
    LookOutlinedButton(onClick = { actions.onSendCode(number.trim()) }, enabled = isEnabled && number.isNotBlank(),
            modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.login_send_code)) }
    if (!isCodeSent) return
    OutlinedTextField(code, { code = it }, label = { Text(stringResource(R.string.login_code)) }, singleLine = true, colors = lookFieldColors(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth().semantics { contentType = ContentType.SmsOtpCode })
    LookButton(onClick = { actions.onCode(code.trim()) }, enabled = isEnabled && code.isNotBlank(),
            modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.login_check_code)) }
}

@Composable
fun EmailField(email: String, onChange: (String) -> Unit) =
        OutlinedTextField(email, onChange, label = { Text(stringResource(R.string.login_email)) }, singleLine = true, colors = lookFieldColors(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth().semantics { contentType = ContentType.EmailAddress })

@Composable
fun PasswordField(password: String, label: String, type: ContentType, onChange: (String) -> Unit) =
        OutlinedTextField(password, onChange, label = { Text(label) }, singleLine = true, colors = lookFieldColors(),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth().semantics { contentType = type })

/** Shown while it is checked whether the signed-in user has a profile. */
@Composable
fun SplashScreen() = LookScreen {
    val scale by rememberInfiniteTransition().animateFloat(1f, 1.15f, infiniteRepeatable(tween(700), RepeatMode.Reverse))
    val name = stringResource(R.string.login_logo)
    Emblem(150.dp, Modifier.align(Alignment.Center).graphicsLayer {
        scaleX = scale
        scaleY = scale
    }.semantics { contentDescription = name })
}

@Preview
@Composable
private fun LoginPreview() = PinderTheme { LoginScreen(null, false, SignInMethod.EMAIL, LoginActions()) }
