package com.pinder.app.login

import androidx.lifecycle.SavedStateHandle
import com.google.firebase.auth.AuthCredential
import com.pinder.app.MainDispatcherExtension
import com.pinder.app.common.Event
import com.pinder.app.common.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when` as whenever

@ExtendWith(MainDispatcherExtension::class)
class LoginViewModelTest {
    private val results = MutableStateFlow<Event<Resource<Boolean>>?>(null)
    private val registrations = MutableStateFlow<Event<Resource<Boolean>>?>(null)
    private val repository = mock(AuthRepository::class.java)
    private val credential = mock(AuthCredential::class.java)

    @BeforeEach
    fun setup() {
        whenever(repository.signInResult).thenReturn(results)
        whenever(repository.registrationResult).thenReturn(registrations)
    }

    @Test
    fun signingIn_showsProgress_andOpensTheApp() {
        val viewModel = login()
        viewModel.checkProfile()
        verify(repository, never()).checkProfile()
        assertEquals(LoginUiState(), viewModel.uiState.value)

        viewModel.signIn(SignInMethod.EMAIL, credential)
        verify(repository).signIn(credential)
        assertEquals(LoginUiState(inProgress = SignInMethod.EMAIL), viewModel.uiState.value)
        whenever(repository.isSignedIn()).thenReturn(true)
        results.value = Event(Resource.success(true))
        assertEquals(LoginUiState(hasProfile = true), viewModel.uiState.value)
        viewModel.leave()
        assertEquals(LoginUiState(), viewModel.uiState.value)
    }

    @Test
    fun accountWithoutAProfile_goesToTheRegistration() {
        whenever(repository.isSignedIn()).thenReturn(true)
        val viewModel = login()
        assertEquals(LoginUiState(isCheckingProfile = true), viewModel.uiState.value)
        viewModel.checkProfile()
        verify(repository).checkProfile()
        results.value = Event(Resource.success(false))
        assertEquals(LoginUiState(isCheckingProfile = true, hasProfile = false), viewModel.uiState.value)

        // The registration was cancelled, which signs out
        viewModel.leave()
        whenever(repository.isSignedIn()).thenReturn(false)
        viewModel.checkProfile()
        assertEquals(LoginUiState(), viewModel.uiState.value)
    }

    @Test
    fun failure_isShownOnce_andSigningInCanBeRepeated() {
        val viewModel = login()
        viewModel.signIn(SignInMethod.EMAIL, credential)
        results.value = Event(Resource.error("Authentication failed.", null))
        assertEquals(LoginUiState(error = LoginError.OTHER), viewModel.uiState.value)
        viewModel.errorShown()
        assertEquals(LoginUiState(), viewModel.uiState.value)
    }

    @Test
    fun newPassword_isAskedFor_andTheResultIsShownOnce() {
        runBlocking { whenever(repository.resetPassword("ania@example.com")).thenReturn(PasswordReset.SENT) }
        val viewModel = login()
        viewModel.resetPassword("ania@example.com")
        assertEquals(LoginUiState(passwordReset = PasswordReset.SENT), viewModel.uiState.value)
        viewModel.passwordResetShown()
        assertEquals(LoginUiState(), viewModel.uiState.value)
    }

    @Test
    fun code_isAskedFor_alsoAfterAndroidClosedTheApp() {
        val saved = SavedStateHandle()
        val viewModel = login(saved)
        viewModel.signInStarted(SignInMethod.PHONE)
        viewModel.codeSent("id")
        assertEquals(LoginUiState(isCodeSent = true), viewModel.uiState.value)
        assertEquals("id", login(saved).verificationId)
        assertEquals(LoginUiState(isCodeSent = true), login(saved).uiState.value)
        viewModel.signInFailed(LoginError.WRONG_PHONE)
        assertEquals(LoginUiState(isCodeSent = true, error = LoginError.WRONG_PHONE), viewModel.uiState.value)
    }

    @Test
    fun registration_withEmail_createsAnAccount() {
        val viewModel = RegistrationViewModel(repository)
        val ania = NewUser("Ania", "Female", "Male", "14/05/1997")
        viewModel.register(ania, NewAccount("ania@example.com", "secret"))
        verify(repository).register("ania@example.com", "secret", ania)
        assertEquals(RegistrationUiState("", isSending = true), viewModel.uiState.value)

        registrations.value = Event(Resource.error("No internet connection", null))
        assertEquals(RegistrationUiState("", error = "No internet connection"), viewModel.uiState.value)

        viewModel.register(ania, NewAccount("ania@example.com", "secret"))
        assertEquals(RegistrationUiState("", isSending = true), viewModel.uiState.value)
        whenever(repository.isSignedIn()).thenReturn(true)
        registrations.value = Event(Resource.success(true))
        assertEquals(RegistrationUiState("", isRegistered = true), viewModel.uiState.value)
    }

    @Test
    fun registration_afterGoogle_createsOnlyAProfile_andSuggestsTheName() {
        whenever(repository.getDisplayName()).thenReturn("Ania Nowak")
        val viewModel = RegistrationViewModel(repository)
        assertEquals("Ania", viewModel.uiState.value.suggestedName)
        val ania = NewUser("Ania", "Female", "Male", "14/05/1997")
        viewModel.register(ania, null)
        verify(repository).createProfile(ania)
        viewModel.cancel()
        verify(repository).cancelRegistration()
    }

    private fun login(saved: SavedStateHandle = SavedStateHandle()) = LoginViewModel(repository, saved)
}
