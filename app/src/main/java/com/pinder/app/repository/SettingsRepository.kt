package com.pinder.app.repository

import androidx.lifecycle.LiveData
import com.pinder.app.persistance.SettingsFirebase
import com.pinder.app.util.Resource

class SettingsRepository(private val settingsFirebase: SettingsFirebase) {
    val date: LiveData<Resource<String>> get() = settingsFirebase.date
    val sortByDistance: LiveData<Resource<Boolean>> get() = settingsFirebase.sortByDistance
    val showMyLocation: LiveData<Resource<Boolean>> get() = settingsFirebase.showMyLocation
    val logoutLiveData: LiveData<Resource<Int>> get() = settingsFirebase.logoutLiveData

    fun updateMyDb(dateValid: Boolean, logoutFlag: Int) = settingsFirebase.updateMyDb(dateValid, logoutFlag)

    fun setDate(date: String) = settingsFirebase.setDate(date)

    fun setSortByDistance(sort: Boolean) = settingsFirebase.setSortByDistance(sort)

    fun setShowMyLocation(show: Boolean) = settingsFirebase.setShowMyLocation(show)

    fun deleteAccount() = settingsFirebase.deleteAccount()

    fun restartMatches() = settingsFirebase.restartMatches()

    fun signOut() = settingsFirebase.signOut()

    fun addMissingGeofireLocations() = settingsFirebase.addMissingGeofireLocations()
}
