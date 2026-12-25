package com.pinder.app.login

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock

class RegistrationErrorTest {
    @Test
    fun everyReason_hasItsOwnMessage() {
        assertEquals("User with that email already exists!", RegistrationError.getMessage(mock(FirebaseAuthUserCollisionException::class.java)))
        assertEquals("Password is too weak", RegistrationError.getMessage(mock(FirebaseAuthWeakPasswordException::class.java)))
        assertEquals("Email address is not valid", RegistrationError.getMessage(mock(FirebaseAuthInvalidCredentialsException::class.java)))
        assertEquals("No internet connection", RegistrationError.getMessage(mock(FirebaseNetworkException::class.java)))
    }

    @Test
    fun unknownReason_isNotReportedAsTakenEmail() {
        assertEquals("Registration failed. Please try again", RegistrationError.getMessage(Exception()))
        assertEquals("Registration failed. Please try again", RegistrationError.getMessage(null))
    }
}
