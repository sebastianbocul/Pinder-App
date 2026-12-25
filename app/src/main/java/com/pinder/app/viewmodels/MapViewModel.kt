package com.pinder.app.viewmodels

import androidx.lifecycle.ViewModel
import com.pinder.app.models.MapUser
import com.pinder.app.repository.MapRepository
import kotlinx.coroutines.flow.StateFlow

class MapViewModel(private val mapRepository: MapRepository) : ViewModel() {
    val currentUser: StateFlow<MapUser?> get() = mapRepository.currentUser
    val matches: StateFlow<List<MapUser>?> get() = mapRepository.matches

    init {
        mapRepository.start()
    }
}
