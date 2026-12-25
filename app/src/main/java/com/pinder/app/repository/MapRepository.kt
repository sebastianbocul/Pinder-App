package com.pinder.app.repository

import com.pinder.app.models.MapUser
import com.pinder.app.persistance.MapFirebase
import kotlinx.coroutines.flow.StateFlow

class MapRepository(private val mapFirebase: MapFirebase) {
    val currentUser: StateFlow<MapUser?> get() = mapFirebase.currentUser
    val matches: StateFlow<List<MapUser>?> get() = mapFirebase.matches

    fun start() = mapFirebase.start()
}
