package com.pinder.app.repository

import com.pinder.app.models.MapUser
import kotlinx.coroutines.flow.StateFlow

interface MapRepository {
    val currentUser: StateFlow<MapUser?>

    /** Matches who show their location. */
    val matches: StateFlow<List<MapUser>?>

    fun start()
}
