package com.pinder.app.userprofile

import com.pinder.app.MainDispatcherExtension
import com.pinder.app.map.MapRepository
import com.pinder.app.map.MapViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mockito.mock
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when` as whenever

@ExtendWith(MainDispatcherExtension::class)
class UserProfileViewModelTest {
    @Test
    fun afterARotation_nothingIsLoadedAgain() {
        val repository = mock(UserProfileRepository::class.java)
        whenever(repository.getProfile("adam")).thenReturn(MutableStateFlow(null))
        whenever(repository.isMatch("adam")).thenReturn(MutableStateFlow(null))
        val viewModel = UserProfileViewModel(repository)

        assertSame(viewModel.getProfile("adam"), viewModel.getProfile("adam"))
        assertSame(viewModel.isMatch("adam"), viewModel.isMatch("adam"))
        verify(repository, times(1)).getProfile("adam")
        verify(repository, times(1)).isMatch("adam")
    }

    @Test
    fun map_startsLoadingAtOnce() {
        val repository = mock(MapRepository::class.java)
        MapViewModel(repository)
        verify(repository).start()
    }
}
