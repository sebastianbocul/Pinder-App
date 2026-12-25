package com.pinder.app.viewmodels;

import androidx.lifecycle.MutableLiveData;

import com.pinder.app.FakePreferences;
import com.pinder.app.InstantExecutorExtension;
import com.pinder.app.repository.SettingsRepository;
import com.pinder.app.util.Resource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(InstantExecutorExtension.class)
class SettingsViewModelTest {
    private final MutableLiveData<Resource<String>> date = new MutableLiveData<>();
    private final MutableLiveData<Resource<Boolean>> location = new MutableLiveData<>();
    private final MutableLiveData<Resource<Boolean>> sort = new MutableLiveData<>();
    private final SettingsRepository repository = mock(SettingsRepository.class);
    private SettingsViewModel viewModel;

    @BeforeEach
    void setup() {
        when(repository.getDate()).thenReturn(date);
        when(repository.getShowMyLocation()).thenReturn(location);
        when(repository.getSortByDistance()).thenReturn(sort);
        viewModel = new SettingsViewModel(repository);
        viewModel.getState().observeForever(state -> {
        });
    }

    @Test
    void settings_areShownWhenAllAreLoaded() {
        date.setValue(Resource.success("14/05/1997"));
        location.setValue(Resource.success(true));
        assertNull(viewModel.getState().getValue());

        sort.setValue(Resource.success(false));
        assertEquals(new SettingsState("14/05/1997", true, false), viewModel.getState().getValue());
        sort.setValue(Resource.success(true));
        assertEquals(new SettingsState("14/05/1997", true, true), viewModel.getState().getValue());
    }

    @Test
    void sortByDistance_isSavedOnThePhoneToo() {
        FakePreferences fake = new FakePreferences();
        viewModel.setSortByDistance(true, fake.preferences);

        // MainFirebase reads it from there as text
        assertEquals(Collections.singletonMap("sortByDistance", "true"), fake.values);
        verify(repository).setSortByDistance(true);
    }
}
