package com.pinder.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.pinder.app.models.MatchesObject
import com.pinder.app.repository.MatchesRepository
import com.pinder.app.util.Resource

class MatchesViewModel(private val matchesRepository: MatchesRepository) : ViewModel() {
    private var matches: LiveData<Resource<ArrayList<MatchesObject>>> = MutableLiveData()

    /** The tag matches are filtered by, or "all". */
    @JvmField
    val tagLD = MutableLiveData(ALL)

    val tags: LiveData<Resource<ArrayList<String>>> get() = matchesRepository.tags

    /** All matches, starting from the one with the newest message. */
    fun getOryginalMatches(): LiveData<Resource<ArrayList<MatchesObject>>> {
        val sorted = MediatorLiveData<Resource<ArrayList<MatchesObject>>>()
        matches = matchesRepository.matches
        sorted.addSource(matches) {
            it.data?.sortBy { match -> match.sortId }
            it.data?.reverse()
            sorted.value = it
        }
        return sorted
    }

    /** Matches with the chosen tag. */
    fun getSortedMatches(): ArrayList<MatchesObject> {
        val all = matches.value?.data ?: ArrayList()
        val tag = tagLD.value
        return if (tag == ALL) all else all.filterTo(ArrayList()) { tag in it.mutualTags }
    }

    fun setTag(tag: String): ArrayList<MatchesObject> {
        tagLD.value = tag
        return getSortedMatches()
    }

    private companion object {
        const val ALL = "all"
    }
}
