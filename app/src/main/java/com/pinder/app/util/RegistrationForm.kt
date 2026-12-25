package com.pinder.app.util

object RegistrationForm {
    /**
     * @param sex null when nothing is selected
     * @return what is wrong with the form, or null when it is correct
     */
    @JvmStatic
    fun getProfileError(name: String, sex: String?, dateOfBirth: String, isDateComplete: Boolean): String? = when {
        !isDateComplete -> "Fill all fields"
        StringDateToAge().stringDateToAge(dateOfBirth) < 18 -> "You must be 18+"
        sex == null || name.isEmpty() -> "Fill all fields"
        else -> null
    }

    @JvmStatic
    fun getAccountError(email: String, password: String, repeatedPassword: String): String? = when {
        email.isEmpty() || password.isEmpty() || repeatedPassword.isEmpty() -> "Fill all fields"
        password.length < 6 -> "Password too short. Minimum length is 6 characters"
        password != repeatedPassword -> "Passwords do not match"
        else -> null
    }
}
