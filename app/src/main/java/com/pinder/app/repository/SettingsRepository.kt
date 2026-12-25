package com.pinder.app.repository

import com.pinder.app.util.Resource
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val date: StateFlow<Resource<String>?>
    val sortByDistance: StateFlow<Resource<Boolean>?>
    val showMyLocation: StateFlow<Resource<Boolean>?>

    /** Loading while the account is being deleted, success when it is gone. Null when nothing happens. */
    val accountDeletion: StateFlow<Resource<Boolean>?>

    fun setDate(date: String)

    fun setSortByDistance(sort: Boolean)

    fun setShowMyLocation(show: Boolean)

    fun deleteAccount()

    fun closeAccountDeletionError()

    /** Forgets everyone's matches with me and their answers to me. */
    fun restartMatches()

    fun signOut()

    /** Debug helper for accounts created before GeoFire was used. The draft database rules do not allow it. */
    fun addMissingGeofireLocations()
}
