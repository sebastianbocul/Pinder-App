package com.pinder.app.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pinder.app.common.Resource
import com.pinder.app.common.whileShown
import com.pinder.app.ui.look.Look
import com.pinder.app.userprofile.ReportRepository
import com.pinder.app.userprofile.today
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** What is saved in the account. */
data class AccountSettings(val birthDate: String, val showMyLocation: Boolean, val sortByDistance: Boolean)

/**
 * @param account null until it is loaded
 * @param accountDeletion null when the account is not being deleted
 * @param hasPassword whether it has to be written before deleting the account
 * @param isReportSent until [SettingsViewModel.reportShown]
 */
data class SettingsUiState(
        val account: AccountSettings? = null,
        val look: Look = Look.DEFAULT,
        val appearance: Appearance = Appearance.PHONE,
        val accountDeletion: Resource<Boolean>? = null,
        val isReportSent: Boolean = false,
        val hasPassword: Boolean = false)

@HiltViewModel
class SettingsViewModel @Inject constructor(
        private val settingsRepository: SettingsRepository,
        private val accountRepository: AccountRepository,
        private val reportRepository: ReportRepository,
        private val phoneSettings: PhoneSettings) : ViewModel() {
    private val isReportSent = MutableStateFlow(false)
    private val account = combine(settingsRepository.date, settingsRepository.showMyLocation, settingsRepository.sortByDistance) { date, showMyLocation, sortByDistance ->
        AccountSettings(
                date?.data ?: return@combine null,
                showMyLocation?.data ?: return@combine null,
                sortByDistance?.data ?: return@combine null)
    }

    val uiState: StateFlow<SettingsUiState> = combine(account, phoneSettings.look, phoneSettings.appearance, accountRepository.deletion, isReportSent) { account, look, appearance, deletion, isReportSent ->
        SettingsUiState(account, look, appearance, deletion, isReportSent, accountRepository.hasPassword)
    }.stateIn(viewModelScope, whileShown, SettingsUiState(look = phoneSettings.look.value, appearance = phoneSettings.appearance.value))

    fun setDate(date: String) = settingsRepository.setDate(date)

    fun setSortByDistance(sort: Boolean) = settingsRepository.setSortByDistance(sort)

    fun setShowMyLocation(show: Boolean) = settingsRepository.setShowMyLocation(show)

    fun setAppearance(appearance: Appearance) = phoneSettings.setAppearance(appearance)

    fun report(message: String) {
        if (message.isBlank()) return
        reportRepository.reportProblem(message.trim(), today())
        isReportSent.value = true
    }

    fun reportShown() {
        isReportSent.value = false
    }

    fun deleteAccount(password: String?) = accountRepository.delete(password)

    fun closeAccountDeletionError() = accountRepository.closeDeletionError()

    fun restartMatches() = settingsRepository.restartMatches()

    fun signOut() = accountRepository.signOut()

    fun addMissingGeofireLocations() = settingsRepository.addMissingGeofireLocations()
}
