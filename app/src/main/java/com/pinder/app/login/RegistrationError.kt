package com.pinder.app.login

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

object RegistrationError {
    /** Explains to the user why the account could not be created. */
    @JvmStatic
    fun getMessage(exception: Exception?) = when (exception) {
        is FirebaseAuthUserCollisionException -> "User with that email already exists!"
        // A subclass of FirebaseAuthInvalidCredentialsException, so it has to be checked first
        is FirebaseAuthWeakPasswordException -> "Password is too weak"
        is FirebaseAuthInvalidCredentialsException -> "Email address is not valid"
        is FirebaseNetworkException -> "No internet connection"
        else -> "Registration failed. Please try again"
    }
}
