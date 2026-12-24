package com.pinder.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.AuthCredential
import com.pinder.app.models.NewUser
import com.pinder.app.repository.AuthRepository
import com.pinder.app.util.Event
import com.pinder.app.util.Resource

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {
    val signInResult: LiveData<Event<Resource<Boolean>>> get() = authRepository.signInResult
    val registrationResult: LiveData<Event<Resource<Boolean>>> get() = authRepository.registrationResult

    fun isSignedIn(): Boolean = authRepository.isSignedIn()

    fun getDisplayName(): String? = authRepository.getDisplayName()

    fun fetchUserData(): LiveData<Resource<Boolean>> = authRepository.fetchUserData()

    fun signIn(credential: AuthCredential) = authRepository.signIn(credential)

    fun checkProfile() = authRepository.checkProfile()

    fun register(email: String, password: String, user: NewUser) = authRepository.register(email, password, user)

    fun createProfile(user: NewUser) = authRepository.createProfile(user)

    fun cancelRegistration() = authRepository.cancelRegistration()
}
