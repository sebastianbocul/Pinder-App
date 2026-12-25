package com.pinder.app.login

import com.pinder.app.common.StringDateToAge

object RegistrationForm {
    /**
     * @param sex null when nothing is selected
     * @param lookingFor null when nothing is selected
     * @param dateOfBirth empty when nothing is selected
     * @return what is wrong with the form, or null when it is correct
     */
    @JvmStatic
    fun getProfileError(name: String, sex: String?, lookingFor: String?, dateOfBirth: String): String? = when {
        dateOfBirth.isEmpty() -> "Fill all fields"
        StringDateToAge().stringDateToAge(dateOfBirth) < 18 -> "You must be 18+"
        sex == null || lookingFor == null || name.isBlank() -> "Fill all fields"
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
