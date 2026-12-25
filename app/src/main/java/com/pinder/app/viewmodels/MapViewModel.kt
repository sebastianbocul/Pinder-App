package com.pinder.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.pinder.app.models.MapUser
import com.pinder.app.repository.MapRepository

class MapViewModel(private val mapRepository: MapRepository) : ViewModel() {
    val currentUser: LiveData<MapUser> get() = mapRepository.currentUser
    val matches: LiveData<List<MapUser>> get() = mapRepository.matches

    init {
        mapRepository.start()
    }
}
