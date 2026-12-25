package com.pinder.app.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pinder.app.common.whileShown
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** @param me null until my location is loaded */
data class MapUiState(val me: MapUser? = null, val matches: List<MapUser> = emptyList())

@HiltViewModel
class MapViewModel @Inject constructor(mapRepository: MapRepository) : ViewModel() {
    val uiState: StateFlow<MapUiState> = combine(mapRepository.currentUser, mapRepository.matches) { me, matches -> MapUiState(me, matches.orEmpty()) }
            .stateIn(viewModelScope, whileShown, MapUiState())

    init {
        mapRepository.start()
    }
}
