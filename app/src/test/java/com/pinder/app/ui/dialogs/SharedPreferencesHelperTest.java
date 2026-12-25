package com.pinder.app.ui.dialogs;

import com.pinder.app.FakePreferences;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SharedPreferencesHelperTest {
    private final FakePreferences fake = new FakePreferences();

    @Test
    void nothingSaved_returnsDefaults() {
        assertEquals("None", SharedPreferencesHelper.getCurrentUserID(fake.context));
        assertEquals("default", SharedPreferencesHelper.getCurrentProfilePicture(fake.context));
    }

    @Test
    void savedValues_areReadBack() {
        SharedPreferencesHelper.setCurrentUserID(fake.context, "adam");
        SharedPreferencesHelper.setCurrentProfilePicture(fake.context, "https://example.com/1.jpg");

        assertEquals("adam", SharedPreferencesHelper.getCurrentUserID(fake.context));
        assertEquals("https://example.com/1.jpg", SharedPreferencesHelper.getCurrentProfilePicture(fake.context));
    }
}
