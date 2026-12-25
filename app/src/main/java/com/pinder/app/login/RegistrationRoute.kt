package com.pinder.app.login

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.facebook.login.LoginManager
import com.pinder.app.R

/** @param withEmail otherwise the account exists already, but without a profile */
@Composable
fun RegistrationRoute(withEmail: Boolean, onRegistered: () -> Unit, onBack: () -> Unit, viewModel: RegistrationViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val registered by rememberUpdatedState(onRegistered)

    fun leave() {
        if (!withEmail) {
            viewModel.cancel()
            LoginManager.getInstance().logOut()
        }
        onBack()
    }
    BackHandler(enabled = !withEmail, ::leave)
    LaunchedEffect(state.isRegistered) {
        if (!state.isRegistered) return@LaunchedEffect
        Toast.makeText(context, R.string.registration_done, Toast.LENGTH_SHORT).show()
        registered()
    }
    RegistrationScreen(withEmail, state.suggestedName, state.isSending, state.error, viewModel::register, ::leave)
}
