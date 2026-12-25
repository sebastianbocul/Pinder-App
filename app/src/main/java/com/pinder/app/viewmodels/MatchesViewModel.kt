package com.pinder.app.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pinder.app.models.MatchesObject
import com.pinder.app.repository.MatchesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * @param tags tags I have in common with any of my matches
 * @param chosenTag the tag matches are filtered by, or null when all are shown
 * @param matches starting from the one with the newest message
 */
data class MatchesState(val tags: List<String>, val chosenTag: String?, val matches: List<MatchesObject>)

class MatchesViewModel(matchesRepository: MatchesRepository) : ViewModel() {
    private val chosenTag = MutableStateFlow<String?>(null)

    /** Null until matches are loaded. */
    val state: StateFlow<MatchesState?> = combine(matchesRepository.matches, chosenTag) { loaded, tag -> loaded?.let { createState(it, tag) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)

    fun chooseTag(tag: String?) {
        chosenTag.value = tag
    }

    private fun createState(all: List<MatchesObject>, chosenTag: String?): MatchesState {
        val tags = all.flatMap { it.mutualTags }.distinct().sorted()
        // The last match with the chosen tag could have disappeared
        val tag = chosenTag.takeIf { it in tags }
        val shown = if (tag == null) all else all.filter { tag in it.mutualTags }
        return MatchesState(tags, tag, shown.sortedByDescending { it.sortId })
    }
}
