package com.pinder.app.repository

import com.pinder.app.persistance.SettingsFirebase
import com.pinder.app.util.Resource
import kotlinx.coroutines.flow.StateFlow

class SettingsRepository(private val settingsFirebase: SettingsFirebase) {
    val date: StateFlow<Resource<String>?> get() = settingsFirebase.date
    val sortByDistance: StateFlow<Resource<Boolean>?> get() = settingsFirebase.sortByDistance
    val showMyLocation: StateFlow<Resource<Boolean>?> get() = settingsFirebase.showMyLocation
    val accountDeletion: StateFlow<Resource<Boolean>?> get() = settingsFirebase.accountDeletion

    fun setDate(date: String) = settingsFirebase.setDate(date)

    fun setSortByDistance(sort: Boolean) = settingsFirebase.setSortByDistance(sort)

    fun setShowMyLocation(show: Boolean) = settingsFirebase.setShowMyLocation(show)

    fun deleteAccount() = settingsFirebase.deleteAccount()

    fun closeAccountDeletionError() = settingsFirebase.closeAccountDeletionError()

    fun restartMatches() = settingsFirebase.restartMatches()

    fun signOut() = settingsFirebase.signOut()

    fun addMissingGeofireLocations() = settingsFirebase.addMissingGeofireLocations()
}
