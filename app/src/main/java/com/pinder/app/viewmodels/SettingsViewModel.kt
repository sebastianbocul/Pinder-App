package com.pinder.app.viewmodels

import android.content.SharedPreferences
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.ViewModel
import com.pinder.app.repository.SettingsRepository
import com.pinder.app.util.Resource

data class SettingsState(val birthDate: String, val showMyLocation: Boolean, val sortByDistance: Boolean)

class SettingsViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {
    /** Has no value until the settings are loaded. */
    val state: LiveData<SettingsState> = MediatorLiveData<SettingsState>().apply {
        val sources = listOf(settingsRepository.date, settingsRepository.showMyLocation, settingsRepository.sortByDistance)
        for (source in sources) addSource(source) {
            value = SettingsState(
                    settingsRepository.date.value?.data ?: return@addSource,
                    settingsRepository.showMyLocation.value?.data ?: return@addSource,
                    settingsRepository.sortByDistance.value?.data ?: return@addSource)
        }
    }
    val accountDeletion: LiveData<Resource<Boolean>?> get() = settingsRepository.accountDeletion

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
