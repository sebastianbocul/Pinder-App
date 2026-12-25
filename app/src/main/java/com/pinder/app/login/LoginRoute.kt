package com.pinder.app.login

import android.widget.Toast
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.facebook.login.LoginManager
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.PhoneAuthProvider
import com.pinder.app.common.BuildVariantsHelper

/** @param onRegister called with false when there is an account, but without a profile */
@Composable
fun LoginRoute(onSignedIn: () -> Unit, onRegister: (withEmail: Boolean) -> Unit, viewModel: LoginViewModel = hiltViewModel()) {
    val activity = checkNotNull(LocalActivity.current)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val signedIn by rememberUpdatedState(onSignedIn)
    val register by rememberUpdatedState(onRegister)
    val providers = rememberSignInProviders(viewModel::signInStarted, viewModel::signIn, viewModel::codeSent, viewModel::signInFailed)
    LifecycleStartEffect(viewModel) {
        viewModel.checkProfile()
        onStopOrDispose {}
    }
    // Told Facebook about each start of the app
    // LaunchedEffect(state.isCheckingProfile) {
    //     if (!state.isCheckingProfile) AppEventsLogger.activateApp(activity.applicationContext as Application)
    // }
    LaunchedEffect(state.error) {
        val error = state.error ?: return@LaunchedEffect
        Toast.makeText(activity, error.message, Toast.LENGTH_LONG).show()
        LoginManager.getInstance().logOut()
        viewModel.errorShown()
    }
    LaunchedEffect(state.passwordReset) {
        val result = state.passwordReset ?: return@LaunchedEffect
        Toast.makeText(activity, result.message, Toast.LENGTH_LONG).show()
        viewModel.passwordResetShown()
    }
    LaunchedEffect(state.hasProfile) {
        val hasProfile = state.hasProfile ?: return@LaunchedEffect
        viewModel.leave()
        if (hasProfile) signedIn() else register(false)
    }
    if (state.isCheckingProfile) return SplashScreen()
    val actions = LoginActions(
            onEmail = { email, password -> viewModel.signIn(SignInMethod.EMAIL, EmailAuthProvider.getCredential(email, password)) },
            onForgottenPassword = viewModel::resetPassword,
            onRegister = { onRegister(true) },
            onFacebook = providers::signInWithFacebook,
            onGoogle = providers::signInWithGoogle,
            onSendCode = providers::sendCode,
            onCode = { code -> viewModel.verificationId?.let { viewModel.signIn(SignInMethod.PHONE, PhoneAuthProvider.getCredential(it, code)) } })
    // The local Firebase has only accounts with email
    LoginScreen(state.inProgress, state.isCodeSent, SignInMethod.EMAIL.takeIf { BuildVariantsHelper.IS_DEBUG }, actions)
}
