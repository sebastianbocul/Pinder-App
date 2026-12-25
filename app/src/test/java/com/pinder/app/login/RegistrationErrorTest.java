package com.pinder.app.login;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class RegistrationErrorTest {
    @Test
    void everyReason_hasItsOwnMessage() {
        assertEquals("User with that email already exists!", RegistrationError.getMessage(mock(FirebaseAuthUserCollisionException.class)));
        assertEquals("Password is too weak", RegistrationError.getMessage(mock(FirebaseAuthWeakPasswordException.class)));
        assertEquals("Email address is not valid", RegistrationError.getMessage(mock(FirebaseAuthInvalidCredentialsException.class)));
        assertEquals("No internet connection", RegistrationError.getMessage(mock(FirebaseNetworkException.class)));
    }

    @Test
    void unknownReason_isNotReportedAsTakenEmail() {
        assertEquals("Registration failed. Please try again", RegistrationError.getMessage(new Exception()));
        assertEquals("Registration failed. Please try again", RegistrationError.getMessage(null));
    }
}
