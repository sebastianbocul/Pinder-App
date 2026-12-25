package com.pinder.app.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pinder.app.cards.MatchingRules
import com.pinder.app.common.BirthDate
import com.pinder.app.common.whileShown
import com.pinder.app.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * @param age null when it is not known
 * @param photos addresses, from the main one; null until they are loaded
 */
data class MeUiState(val name: String = "", val age: Int? = null, val photos: List<String>? = null)

/** My profile the way others see it at first. */
@HiltViewModel
class MeViewModel @Inject constructor(profileRepository: ProfileRepository, settingsRepository: SettingsRepository) : ViewModel() {
    val uiState: StateFlow<MeUiState> = combine(profileRepository.name, settingsRepository.date, profileRepository.images) { name, birthDate, photos ->
        MeUiState(name?.data.orEmpty(), birthDate?.data?.takeIf { BirthDate.toMillis(it) != null }?.let(MatchingRules::ageOrNull), photos?.run { data.orEmpty().toList() })
    }.stateIn(viewModelScope, whileShown, MeUiState())

    init {
        profileRepository.loadImages()
    }
}
