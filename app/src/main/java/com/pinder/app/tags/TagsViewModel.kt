package com.pinder.app.tags

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pinder.app.common.whileShown
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.plus

/**
 * @param mine null until they are loaded
 * @param popular tags of everyone, from the most popular one
 */
data class TagsUiState(val mine: List<TagsObject>? = null, val popular: List<PopularTagsObject> = emptyList())

@HiltViewModel
class TagsViewModel @Inject constructor(private val tagsRepository: TagsRepository, popularTagsRepository: PopularTagsRepository) : ViewModel() {
    /**
     * The repository changes its lists, so the screen gets copies. Firebase reports tags one by one;
     * the main dispatcher, unlike the immediate one of viewModelScope, sorts them once after the whole group.
     */
    val uiState: StateFlow<TagsUiState> = combine(tagsRepository.allTags, popularTagsRepository.allPopularTags) { mine, popular ->
        TagsUiState(mine?.run { data.orEmpty().toList() }, popular?.data.orEmpty().sortedByDescending { it.tagPopularity })
    }.stateIn(viewModelScope + Dispatchers.Main, whileShown, TagsUiState())

    /** @param old the tag before editing, or null when it is a new one */
    fun saveTag(old: TagsObject?, new: TagsObject) {
        if (old == new) return
        if (old != null && old.tagName != new.tagName) removeTag(old)
        tagsRepository.addTag(new)
    }

    fun removeTag(tag: TagsObject) = tagsRepository.deleteTag(tag)
}
