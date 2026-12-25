package com.pinder.app.repository

import com.google.firebase.auth.AuthCredential
import com.pinder.app.models.NewUser
import com.pinder.app.persistance.AuthFirebase
import com.pinder.app.util.Event
import com.pinder.app.util.Resource
import kotlinx.coroutines.flow.StateFlow

class AuthRepository(private val authFirebase: AuthFirebase) {
    val signInResult: StateFlow<Event<Resource<Boolean>>?> get() = authFirebase.signInResult
    val registrationResult: StateFlow<Event<Resource<Boolean>>?> get() = authFirebase.registrationResult

    fun isSignedIn(): Boolean = authFirebase.isSignedIn()

    fun getDisplayName(): String? = authFirebase.getDisplayName()

    fun signIn(credential: AuthCredential) = authFirebase.signIn(credential)

    fun checkProfile() = authFirebase.checkProfile()

    fun register(email: String, password: String, user: NewUser) = authFirebase.register(email, password, user)

    fun createProfile(user: NewUser) = authFirebase.createProfile(user)

    fun cancelRegistration() = authFirebase.cancelRegistration()
}
