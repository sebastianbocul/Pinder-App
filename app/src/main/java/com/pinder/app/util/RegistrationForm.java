package com.pinder.app.util;

import androidx.annotation.Nullable;

public class RegistrationForm {
    /**
     * @param sex null when nothing is selected
     * @return what is wrong with the form, or null when it is correct
     */
    @Nullable
    public static String getProfileError(String name, @Nullable String sex, String dateOfBirth, boolean isDateComplete) {
        if (!isDateComplete) return "Fill all fields";
        if (new StringDateToAge().stringDateToAge(dateOfBirth) < 18) return "You must be 18+";
        if (sex == null || name.isEmpty()) return "Fill all fields";
        return null;
    }

    @Nullable
    public static String getAccountError(String email, String password, String repeatedPassword) {
        if (email.isEmpty() || password.isEmpty() || repeatedPassword.isEmpty()) return "Fill all fields";
        if (password.length() < 6) return "Password too short. Minimum length is 6 characters";
        if (!password.equals(repeatedPassword)) return "Passwords do not match";
        return null;
    }
}
