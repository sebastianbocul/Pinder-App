package com.pinder.app.matches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pinder.app.common.whileShown
import com.pinder.app.tags.PREFERENCES_TAG
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * @param tags tags I have in common with any of my matches
 * @param chosenTag the tag matches are filtered by, or null when all are shown
 * @param matches starting from the one with the newest message
 */
data class MatchesUiState(val tags: List<String>, val chosenTag: String?, val matches: List<MatchesObject>)

@HiltViewModel
class MatchesViewModel @Inject constructor(matchesRepository: MatchesRepository) : ViewModel() {
    private val chosenTag = MutableStateFlow<String?>(null)

    /** Null until matches are loaded. */
    val uiState: StateFlow<MatchesUiState?> = combine(matchesRepository.matches, chosenTag) { loaded, tag -> loaded?.let { createState(it, tag) } }
            .stateIn(viewModelScope, whileShown, null)

    fun chooseTag(tag: String?) {
        chosenTag.value = tag
    }

    private fun createState(all: List<MatchesObject>, chosenTag: String?): MatchesUiState {
        val tags = (all.flatMap { it.mutualTags }.distinct() - PREFERENCES_TAG).sorted()
        // The last match with the chosen tag could have disappeared
        val tag = chosenTag.takeIf { it in tags }
        val shown = if (tag == null) all else all.filter { tag in it.mutualTags }
        return MatchesUiState(tags, tag, shown.sortedByDescending { it.sortId })
    }
}
