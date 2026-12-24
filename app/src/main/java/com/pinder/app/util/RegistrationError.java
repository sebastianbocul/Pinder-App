package com.pinder.app.util;

import androidx.annotation.Nullable;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;

public class RegistrationError {
    /**
     * Explains to the user why the account could not be created.
     */
    public static String getMessage(@Nullable Exception exception) {
        if (exception instanceof FirebaseAuthUserCollisionException) {
            return "User with that email already exists!";
        }
        // A subclass of FirebaseAuthInvalidCredentialsException, so it has to be checked first
        if (exception instanceof FirebaseAuthWeakPasswordException) {
            return "Password is too weak";
        }
        if (exception instanceof FirebaseAuthInvalidCredentialsException) {
            return "Email address is not valid";
        }
        if (exception instanceof FirebaseNetworkException) {
            return "No internet connection";
        }
        return "Registration failed. Please try again";
    }
}
