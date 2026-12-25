package com.pinder.app.viewmodels

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pinder.app.repository.SettingsRepository
import com.pinder.app.util.Resource
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class SettingsState(val birthDate: String, val showMyLocation: Boolean, val sortByDistance: Boolean)

class SettingsViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {
    /** Null until the settings are loaded. */
    val state: StateFlow<SettingsState?> = combine(
            settingsRepository.date, settingsRepository.showMyLocation, settingsRepository.sortByDistance) { date, showMyLocation, sortByDistance ->
        SettingsState(
                date?.data ?: return@combine null,
                showMyLocation?.data ?: return@combine null,
                sortByDistance?.data ?: return@combine null)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)
    val accountDeletion: StateFlow<Resource<Boolean>?> get() = settingsRepository.accountDeletion

    fun setDate(date: String) = settingsRepository.setDate(date)

    /** The search for people reads it from the phone. */
    fun setSortByDistance(sort: Boolean, preferences: SharedPreferences) {
        preferences.edit().putString("sortByDistance", sort.toString()).apply()
        settingsRepository.setSortByDistance(sort)
    }

    fun setShowMyLocation(show: Boolean) = settingsRepository.setShowMyLocation(show)

    fun deleteAccount() = settingsRepository.deleteAccount()

    fun closeAccountDeletionError() = settingsRepository.closeAccountDeletionError()

    fun restartMatches() = settingsRepository.restartMatches()

    fun signOut() = settingsRepository.signOut()

    fun addMissingGeofireLocations() = settingsRepository.addMissingGeofireLocations()
}
