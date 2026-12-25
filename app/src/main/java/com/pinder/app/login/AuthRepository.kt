package com.pinder.app.login

import com.google.firebase.auth.AuthCredential
import com.pinder.app.common.Event
import com.pinder.app.common.Resource
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    /** True when the signed-in user has a profile, false when it still has to be created. */
    val signInResult: StateFlow<Event<Resource<Boolean>>?>
    val registrationResult: StateFlow<Event<Resource<Boolean>>?>

    fun isSignedIn(): Boolean

    /** The name from Google or Facebook, if there is one. */
    fun getDisplayName(): String?

    fun signIn(credential: AuthCredential)

    /** Sends a message with a link to set a new password. */
    suspend fun resetPassword(email: String): PasswordReset

    /** Reports in signInResult whether the signed-in user has a profile. */
    fun checkProfile()

    fun register(email: String, password: String, user: NewUser)

    /** For a user who is signed in already but has no profile. */
    fun createProfile(user: NewUser)

    /** Removes an account that has no profile yet. */
    fun cancelRegistration()
}
