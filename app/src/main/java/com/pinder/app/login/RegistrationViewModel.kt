package com.pinder.app.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
 * @param suggestedName the first name from Google or Facebook, or empty
 * @param error why the last attempt failed, or null
 */
data class RegistrationUiState(val suggestedName: String, val isSending: Boolean = false, val error: String? = null, val isRegistered: Boolean = false)

/** Creates a profile, and with email also an account. */
@HiltViewModel
class RegistrationViewModel @Inject constructor(private val authRepository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(RegistrationUiState(authRepository.getDisplayName().orEmpty().substringBefore(" ")))
    val uiState: StateFlow<RegistrationUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.registrationResult.collect { event -> event?.getContentIfNotHandled()?.let(::showResult) }
        }
    }

    /** @param account null for somebody who is signed in already */
    fun register(user: NewUser, account: NewAccount?) {
        _uiState.update { it.copy(isSending = true, error = null) }
        if (account == null) authRepository.createProfile(user) else authRepository.register(account.email, account.password, user)
    }

    /** Removes the account, which has no profile yet. */
    fun cancel() = authRepository.cancelRegistration()

    private fun showResult(result: Resource<Boolean>) = _uiState.update {
        if (result.status == Status.ERROR) it.copy(isSending = false, error = result.message)
        else it.copy(isSending = false, isRegistered = authRepository.isSignedIn())
    }
}
