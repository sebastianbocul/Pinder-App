package com.pinder.app.common

import com.pinder.app.FakePreferences
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SharedPreferencesHelperTest {
    private val fake = FakePreferences()

    @Test
    fun nothingSaved_returnsDefaults() {
        assertEquals("None", SharedPreferencesHelper.getCurrentUserID(fake.context))
        assertEquals("default", SharedPreferencesHelper.getCurrentProfilePicture(fake.context))
    }

    @Test
    fun savedValues_areReadBack() {
        SharedPreferencesHelper.setCurrentUserID(fake.context, "adam")
        SharedPreferencesHelper.setCurrentProfilePicture(fake.context, "https://example.com/1.jpg")

        assertEquals("adam", SharedPreferencesHelper.getCurrentUserID(fake.context))
        assertEquals("https://example.com/1.jpg", SharedPreferencesHelper.getCurrentProfilePicture(fake.context))
    }
}
