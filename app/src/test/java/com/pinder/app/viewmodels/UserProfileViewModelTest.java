package com.pinder.app.viewmodels;

import androidx.lifecycle.MutableLiveData;

import com.pinder.app.InstantExecutorExtension;
import com.pinder.app.repository.MapRepository;
import com.pinder.app.repository.UserProfileRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(InstantExecutorExtension.class)
class UserProfileViewModelTest {
    @Test
    void afterARotation_nothingIsLoadedAgain() {
        UserProfileRepository repository = mock(UserProfileRepository.class);
        when(repository.getProfile("adam")).thenReturn(new MutableLiveData<>());
        when(repository.isMatch("adam")).thenReturn(new MutableLiveData<>());
        UserProfileViewModel viewModel = new UserProfileViewModel(repository);

        assertSame(viewModel.getProfile("adam"), viewModel.getProfile("adam"));
        assertSame(viewModel.isMatch("adam"), viewModel.isMatch("adam"));
        verify(repository, times(1)).getProfile("adam");
        verify(repository, times(1)).isMatch("adam");
    }

    @Test
    void map_startsLoadingAtOnce() {
        MapRepository repository = mock(MapRepository.class);
        new MapViewModel(repository);
        verify(repository).start();
    }
}
