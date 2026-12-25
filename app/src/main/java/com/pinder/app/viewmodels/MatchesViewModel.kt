package com.pinder.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.pinder.app.models.MatchesObject
import com.pinder.app.repository.MatchesRepository

/**
 * @param tags tags I have in common with any of my matches
 * @param chosenTag the tag matches are filtered by, or null when all are shown
 * @param matches starting from the one with the newest message
 */
data class MatchesState(val tags: List<String>, val chosenTag: String?, val matches: List<MatchesObject>)

class MatchesViewModel(matchesRepository: MatchesRepository) : ViewModel() {
    private val chosenTag = MutableLiveData<String?>(null)

    /** Has no value until matches are loaded. */
    val state: LiveData<MatchesState> = MediatorLiveData<MatchesState>().apply {
        val loaded = matchesRepository.matches
        fun update() {
            value = createState(loaded.value ?: return, chosenTag.value)
        }
        addSource(loaded) { update() }
        addSource(chosenTag) { update() }
    }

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
