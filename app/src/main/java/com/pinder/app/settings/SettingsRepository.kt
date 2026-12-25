package com.pinder.app.settings

import com.pinder.app.common.Resource
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val date: StateFlow<Resource<String>?>
    val sortByDistance: StateFlow<Resource<Boolean>?>
    val showMyLocation: StateFlow<Resource<Boolean>?>

    fun setDate(date: String)

    fun setSortByDistance(sort: Boolean)

    fun setShowMyLocation(show: Boolean)

    /** Forgets everyone's matches with me and their answers to me. */
    fun restartMatches()

    /** Debug helper for accounts created before GeoFire was used. The draft database rules do not allow it. */
    fun addMissingGeofireLocations()
}
