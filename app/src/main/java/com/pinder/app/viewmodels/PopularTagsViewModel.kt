package com.pinder.app.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pinder.app.models.PopularTagsObject
import com.pinder.app.repository.PopularTagsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.plus

class PopularTagsViewModel(popularTagsRepository: PopularTagsRepository) : ViewModel() {
    /**
     * All tags, from the most popular one. Firebase reports them one by one; the main dispatcher,
     * unlike the immediate one of viewModelScope, sorts them once after the whole group.
     */
    val tags: StateFlow<List<PopularTagsObject>?> = popularTagsRepository.allPopularTags
            .map { it?.run { data.orEmpty().sortedByDescending { tag -> tag.tagPopularity } } }
            .stateIn(viewModelScope + Dispatchers.Main, SharingStarted.WhileSubscribed(), null)
}
