package com.pinder.app.settings

import com.pinder.app.FakePreferences
import com.pinder.app.MainDispatcherExtension
import com.pinder.app.MainDispatcherExtension.Companion.show
import com.pinder.app.common.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when` as whenever

@ExtendWith(MainDispatcherExtension::class)
class SettingsViewModelTest {
    private val date = MutableStateFlow<Resource<String>?>(null)
    private val location = MutableStateFlow<Resource<Boolean>?>(null)
    private val sort = MutableStateFlow<Resource<Boolean>?>(null)
    private val repository = mock(SettingsRepository::class.java)
    private lateinit var viewModel: SettingsViewModel

    @BeforeEach
    fun setup() {
        whenever(repository.date).thenReturn(date)
        whenever(repository.showMyLocation).thenReturn(location)
        whenever(repository.sortByDistance).thenReturn(sort)
        viewModel = SettingsViewModel(repository, mock(AccountRepository::class.java))
        show(viewModel.state)
    }

    @Test
    fun settings_areShownWhenAllAreLoaded() {
        date.value = Resource.success("14/05/1997")
        location.value = Resource.success(true)
        assertNull(viewModel.state.value)

        sort.value = Resource.success(false)
        assertEquals(SettingsState("14/05/1997", true, false), viewModel.state.value)
        sort.value = Resource.success(true)
        assertEquals(SettingsState("14/05/1997", true, true), viewModel.state.value)
    }

    @Test
    fun sortByDistance_isSavedOnThePhoneToo() {
        val fake = FakePreferences()
        viewModel.setSortByDistance(true, fake.preferences)

        // MainFirebase reads it from there as text
        assertEquals(mapOf("sortByDistance" to "true"), fake.values)
        verify(repository).setSortByDistance(true)
    }
}
