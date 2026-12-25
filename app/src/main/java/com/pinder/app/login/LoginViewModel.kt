package com.pinder.app.login

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.AuthCredential
import com.pinder.app.common.Resource
import com.pinder.app.common.Resource.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * @param isCheckingProfile somebody is signed in, and it is not known yet whether they have a profile
 * @param inProgress the chosen way of signing in, or null when nothing happens
 * @param isCodeSent whether a message with a code was sent to the phone
 * @param error why signing in failed, until it is shown
 * @param passwordReset what happened after asking for a new password, until it is shown
 * @param hasProfile where to go next: to the app, or to the registration. Null when nobody has signed in
 */
data class LoginUiState(
        val isCheckingProfile: Boolean = false,
        val inProgress: SignInMethod? = null,
        val isCodeSent: Boolean = false,
        val error: LoginError? = null,
        val passwordReset: PasswordReset? = null,
        val hasProfile: Boolean? = null)

@HiltViewModel
class LoginViewModel @Inject constructor(private val authRepository: AuthRepository, private val saved: SavedStateHandle) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState(isCheckingProfile = authRepository.isSignedIn(), isCodeSent = verificationId != null))
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    /** Which message with a code was sent to the phone. Android may close the app while the code is being read. */
    val verificationId: String? get() = saved[VERIFICATION_ID]

    init {
        viewModelScope.launch {
            authRepository.signInResult.collect { event -> event?.getContentIfNotHandled()?.let(::showResult) }
        }
    }

    /** Also after coming back from the registration, which signs out when it is cancelled. */
    fun checkProfile() {
        val isSignedIn = authRepository.isSignedIn()
        _uiState.update { it.copy(isCheckingProfile = isSignedIn) }
        if (isSignedIn) authRepository.checkProfile()
    }

    fun signInStarted(method: SignInMethod) = _uiState.update { it.copy(inProgress = method) }

    fun signIn(method: SignInMethod, credential: AuthCredential) {
        signInStarted(method)
        authRepository.signIn(credential)
    }

    fun resetPassword(email: String) {
        signInStarted(SignInMethod.EMAIL)
        viewModelScope.launch {
            val result = authRepository.resetPassword(email)
            _uiState.update { it.copy(inProgress = null, passwordReset = result) }
        }
    }

    fun passwordResetShown() = _uiState.update { it.copy(passwordReset = null) }

    fun codeSent(verificationId: String) {
        saved[VERIFICATION_ID] = verificationId
        _uiState.update { it.copy(inProgress = null, isCodeSent = true) }
    }

    fun signInFailed(error: LoginError) = _uiState.update { it.copy(inProgress = null, error = error) }

    fun errorShown() = _uiState.update { it.copy(error = null) }

    /** The next screen was opened. */
    fun leave() = _uiState.update { it.copy(hasProfile = null) }

    private fun showResult(result: Resource<Boolean>) = _uiState.update {
        when {
            result.status == Status.ERROR -> it.copy(isCheckingProfile = false, inProgress = null, error = LoginError.OTHER)
            authRepository.isSignedIn() -> it.copy(inProgress = null, hasProfile = result.data == true)
            else -> it.copy(inProgress = null)
        }
    }

    private companion object {
        const val VERIFICATION_ID = "verificationId"
    }
}
