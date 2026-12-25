package com.pinder.app.common

import com.pinder.app.FakePreferences
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SharedPreferencesHelperTest {
    private val fake = FakePreferences()

    @Test
    fun nothingSaved_returnsDefaults() {
        assertEquals("default", SharedPreferencesHelper.getCurrentProfilePicture(fake.context))
    }

    @Test
    fun savedValues_areReadBack() {
        SharedPreferencesHelper.setCurrentProfilePicture(fake.context, "https://example.com/1.jpg")

        assertEquals("https://example.com/1.jpg", SharedPreferencesHelper.getCurrentProfilePicture(fake.context))
    }
}
