package com.pinder.app.login;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class RegistrationFormTest {
    private static String bornYearsAgo(int years) {
        return LocalDate.now().minusYears(years).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    @Test
    void completeProfile_isAccepted() {
        assertNull(RegistrationForm.getProfileError("Ania", "Female", bornYearsAgo(18)));
    }

    @Test
    void missingField_isReported() {
        assertEquals("Fill all fields", RegistrationForm.getProfileError("", "Female", bornYearsAgo(30)));
        assertEquals("Fill all fields", RegistrationForm.getProfileError("Ania", null, bornYearsAgo(30)));
        assertEquals("Fill all fields", RegistrationForm.getProfileError("Ania", "Female", ""));
    }

    @Test
    void minor_isRejected() {
        assertEquals("You must be 18+", RegistrationForm.getProfileError("Ania", "Female", bornYearsAgo(17)));
    }

    @Test
    void account_needsEmailAndMatchingPassword() {
        assertNull(RegistrationForm.getAccountError("ania@example.com", "secret", "secret"));
        assertEquals("Fill all fields", RegistrationForm.getAccountError("", "secret", "secret"));
        assertEquals("Password too short. Minimum length is 6 characters", RegistrationForm.getAccountError("ania@example.com", "short", "short"));
        assertEquals("Passwords do not match", RegistrationForm.getAccountError("ania@example.com", "secret", "Secret"));
    }
}
