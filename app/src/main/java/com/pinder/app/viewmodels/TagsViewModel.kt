package com.pinder.app.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pinder.app.models.TagsObject
import com.pinder.app.repository.TagsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class TagsViewModel(private val tagsRepository: TagsRepository) : ViewModel() {
    /** My tags. Null until they are loaded. The repository changes its list, so the screen gets a copy. */
    val tags: StateFlow<List<TagsObject>?> = tagsRepository.allTags
            .map { it?.run { data.orEmpty().toList() } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)

    /** @param old the tag before editing, or null when it is a new one */
    fun saveTag(old: TagsObject?, new: TagsObject) {
        if (old == new) return
        if (old != null && old.tagName != new.tagName) removeTag(old)
        tagsRepository.addTag(new)
    }

    fun removeTag(tag: TagsObject) = tagsRepository.deleteTag(tag)
}
