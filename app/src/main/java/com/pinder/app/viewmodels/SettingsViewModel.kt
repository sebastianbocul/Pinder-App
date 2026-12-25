package com.pinder.app.viewmodels

import android.content.SharedPreferences
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.pinder.app.repository.SettingsRepository
import com.pinder.app.util.Resource

class SettingsViewModel(private val settingsRepository: SettingsRepository) : ViewModel() {
    val date: LiveData<Resource<String>> get() = settingsRepository.date
    val sortByDistance: LiveData<Resource<Boolean>> get() = settingsRepository.sortByDistance
    val showMyLocation: LiveData<Resource<Boolean>> get() = settingsRepository.showMyLocation
    val logoutLiveData: LiveData<Resource<Int>> get() = settingsRepository.logoutLiveData

    fun updateMyDb(dateValid: Boolean, logoutFlag: Int) = settingsRepository.updateMyDb(dateValid, logoutFlag)

    fun setDate(date: String) = settingsRepository.setDate(date)

    fun setSortByDistance(sort: Boolean, preferences: SharedPreferences) {
        preferences.edit().putString("sortByDistance", sort.toString()).apply()
        settingsRepository.setSortByDistance(sort)
    }

    fun setShowMyLocation(show: Boolean) = settingsRepository.setShowMyLocation(show)

    fun deleteAccount() = settingsRepository.deleteAccount()

    fun restartMatches() = settingsRepository.restartMatches()

    fun signOut() = settingsRepository.signOut()

    fun addMissingGeofireLocations() = settingsRepository.addMissingGeofireLocations()
}
