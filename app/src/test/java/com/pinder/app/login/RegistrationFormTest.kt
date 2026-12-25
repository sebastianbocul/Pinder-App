package com.pinder.app.login

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class RegistrationFormTest {
    private fun bornYearsAgo(years: Int): String {
        return LocalDate.now().minusYears(years.toLong()).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    }

    @Test
    fun completeProfile_isAccepted() {
        assertNull(RegistrationForm.getProfileError("Ania", "Female", "Male", bornYearsAgo(18)))
    }

    @Test
    fun missingField_isReported() {
        assertEquals("Fill all fields", RegistrationForm.getProfileError("", "Female", "Male", bornYearsAgo(30)))
        assertEquals("Fill all fields", RegistrationForm.getProfileError("Ania", null, "Male", bornYearsAgo(30)))
        assertEquals("Fill all fields", RegistrationForm.getProfileError("Ania", "Female", null, bornYearsAgo(30)))
        assertEquals("Fill all fields", RegistrationForm.getProfileError("Ania", "Female", "Male", ""))
    }

    @Test
    fun minor_isRejected() {
        assertEquals("You must be 18+", RegistrationForm.getProfileError("Ania", "Female", "Male", bornYearsAgo(17)))
    }

    @Test
    fun account_needsEmailAndMatchingPassword() {
        assertNull(RegistrationForm.getAccountError("ania@example.com", "secret", "secret"))
        assertEquals("Fill all fields", RegistrationForm.getAccountError("", "secret", "secret"))
        assertEquals("Password too short. Minimum length is 6 characters", RegistrationForm.getAccountError("ania@example.com", "short", "short"))
        assertEquals("Passwords do not match", RegistrationForm.getAccountError("ania@example.com", "secret", "Secret"))
    }
}
