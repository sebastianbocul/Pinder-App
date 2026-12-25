package com.pinder.app.settings

import com.pinder.app.MainDispatcherExtension
import com.pinder.app.MainDispatcherExtension.Companion.show
import com.pinder.app.common.Resource
import com.pinder.app.same
import com.pinder.app.textLike
import com.pinder.app.ui.look.Look
import com.pinder.app.userprofile.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.`when` as whenever

@ExtendWith(MainDispatcherExtension::class)
class SettingsViewModelTest {
    private val date = MutableStateFlow<Resource<String>?>(null)
    private val location = MutableStateFlow<Resource<Boolean>?>(null)
    private val sort = MutableStateFlow<Resource<Boolean>?>(null)
    private val deletion = MutableStateFlow<Resource<Boolean>?>(null)
    private val appearance = MutableStateFlow(Appearance.DARK)
    private val repository = mock(SettingsRepository::class.java)
    private val accounts = mock(AccountRepository::class.java)
    private val reports = mock(ReportRepository::class.java)
    private val phone = mock(PhoneSettings::class.java)
    private lateinit var viewModel: SettingsViewModel

    @BeforeEach
    fun setup() {
        whenever(repository.date).thenReturn(date)
        whenever(repository.showMyLocation).thenReturn(location)
        whenever(repository.sortByDistance).thenReturn(sort)
        whenever(accounts.deletion).thenReturn(deletion)
        whenever(phone.appearance).thenReturn(appearance)
        whenever(phone.look).thenReturn(MutableStateFlow(Look.DEFAULT))
        viewModel = SettingsViewModel(repository, accounts, reports, phone)
        show(viewModel.uiState)
    }

    @Test
    fun accountSettings_areShownWhenAllAreLoaded() {
        date.value = Resource.success("14/05/1997")
        location.value = Resource.success(true)
        assertEquals(SettingsUiState(appearance = Appearance.DARK), viewModel.uiState.value)
        sort.value = Resource.success(false)
        assertEquals(AccountSettings("14/05/1997", true, false), viewModel.uiState.value.account)
        sort.value = Resource.success(true)
        assertEquals(AccountSettings("14/05/1997", true, true), viewModel.uiState.value.account)
    }

    @Test
    fun appearanceAndDeletion_areShownAtOnce() {
        appearance.value = Appearance.LIGHT
        assertEquals(Appearance.LIGHT, viewModel.uiState.value.appearance)
        val failed = Resource.error("No internet", false)
        deletion.value = failed
        assertEquals(failed, viewModel.uiState.value.accountDeletion)
    }

    @Test
    fun report_isTrimmedAndDated_andTheUserIsToldOnce() {
        viewModel.report("The map is empty\n")
        verify(reports).reportProblem(same("The map is empty"), textLike("\\d{4}-\\d{2}-\\d{2}"))
        assertTrue(viewModel.uiState.value.isReportSent)
        viewModel.reportShown()
        assertFalse(viewModel.uiState.value.isReportSent)
    }

    @Test
    fun emptyReport_isNotSent() {
        viewModel.report(" \n")
        verifyNoInteractions(reports)
        assertFalse(viewModel.uiState.value.isReportSent)
    }

    @Test
    fun otherChanges_arePassedOn() {
        viewModel.setDate("14/05/1997")
        verify(repository).setDate("14/05/1997")
        viewModel.setShowMyLocation(true)
        verify(repository).setShowMyLocation(true)
        viewModel.setSortByDistance(true)
        verify(repository).setSortByDistance(true)
        viewModel.setAppearance(Appearance.LIGHT)
        verify(phone).setAppearance(Appearance.LIGHT)
        viewModel.deleteAccount("secret")
        verify(accounts).delete("secret")
        viewModel.closeAccountDeletionError()
        verify(accounts).closeDeletionError()
        viewModel.restartMatches()
        verify(repository).restartMatches()
        viewModel.signOut()
        verify(accounts).signOut()
        viewModel.addMissingGeofireLocations()
        verify(repository).addMissingGeofireLocations()
    }
}
