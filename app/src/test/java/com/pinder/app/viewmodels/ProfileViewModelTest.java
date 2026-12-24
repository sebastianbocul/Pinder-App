package com.pinder.app.viewmodels;

import androidx.lifecycle.MutableLiveData;

import com.pinder.app.InstantExecutorExtension;
import com.pinder.app.repository.ProfileRepository;
import com.pinder.app.util.Resource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(InstantExecutorExtension.class)
class ProfileViewModelTest {
    private final MutableLiveData<Resource<String>> name = new MutableLiveData<>();
    private final MutableLiveData<Resource<String>> description = new MutableLiveData<>();
    private ProfileRepository repository;
    private ProfileViewModel viewModel;

    @BeforeEach
    void setup() {
        repository = mock(ProfileRepository.class);
        when(repository.getName()).thenReturn(name);
        when(repository.getDescription()).thenReturn(description);
        viewModel = new ProfileViewModel(repository);
    }

    @Test
    void beforeProfileIsLoaded_nothingIsSaved() {
        viewModel.saveUserInformation("", "");
        viewModel.saveUserInformation("Ania", "Bio");

        verify(repository, never()).saveUserInformation(any(), any());
    }

    @Test
    void unchangedProfile_isNotSaved() {
        name.setValue(Resource.success("Ania"));
        viewModel.saveUserInformation("Ania", "");
        description.setValue(Resource.success("Bio"));
        viewModel.saveUserInformation("Ania", "Bio");

        verify(repository, never()).saveUserInformation(any(), any());
    }

    @Test
    void changedOrClearedDescription_isSaved() {
        name.setValue(Resource.success("Ania"));
        viewModel.saveUserInformation("Ania", "Bio");
        description.setValue(Resource.success("Bio"));
        viewModel.saveUserInformation("Ania", "");

        verify(repository).saveUserInformation("Ania", "Bio");
        verify(repository).saveUserInformation("Ania", "");
    }
}
