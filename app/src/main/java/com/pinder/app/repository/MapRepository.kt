package com.pinder.app.repository

import androidx.lifecycle.LiveData
import com.pinder.app.models.MapUser
import com.pinder.app.persistance.MapFirebase

class MapRepository(private val mapFirebase: MapFirebase) {
    val currentUser: LiveData<MapUser> get() = mapFirebase.currentUser
    val matches: LiveData<List<MapUser>> get() = mapFirebase.matches

    fun start() = mapFirebase.start()
}
