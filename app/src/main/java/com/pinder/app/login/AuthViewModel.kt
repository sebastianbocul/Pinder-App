package com.pinder.app.login

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.AuthCredential
import com.pinder.app.common.Event
import com.pinder.app.common.Resource
import kotlinx.coroutines.flow.StateFlow

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {
    val signInResult: StateFlow<Event<Resource<Boolean>>?> get() = authRepository.signInResult
    val registrationResult: StateFlow<Event<Resource<Boolean>>?> get() = authRepository.registrationResult

    fun isSignedIn(): Boolean = authRepository.isSignedIn()

    fun getDisplayName(): String? = authRepository.getDisplayName()

    fun signIn(credential: AuthCredential) = authRepository.signIn(credential)

    fun checkProfile() = authRepository.checkProfile()

    fun register(email: String, password: String, user: NewUser) = authRepository.register(email, password, user)

    fun createProfile(user: NewUser) = authRepository.createProfile(user)

    fun cancelRegistration() = authRepository.cancelRegistration()
}
