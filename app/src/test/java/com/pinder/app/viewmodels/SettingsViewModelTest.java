package com.pinder.app.viewmodels;

import com.pinder.app.FakePreferences;
import com.pinder.app.repository.SettingsRepository;

import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SettingsViewModelTest {
    @Test
    void sortByDistance_isSavedOnThePhoneToo() {
        SettingsRepository repository = mock(SettingsRepository.class);
        FakePreferences fake = new FakePreferences();

        new SettingsViewModel(repository).setSortByDistance(true, fake.preferences);

        // MainFirebase reads it from there as text
        assertEquals(Collections.singletonMap("sortByDistance", "true"), fake.values);
        verify(repository).setSortByDistance(true);
    }
}
