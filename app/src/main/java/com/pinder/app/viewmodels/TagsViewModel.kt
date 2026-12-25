package com.pinder.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.pinder.app.models.TagsObject
import com.pinder.app.repository.TagsRepository

class TagsViewModel(private val tagsRepository: TagsRepository) : ViewModel() {
    /** My tags. Has no value until they are loaded. The repository changes its list, so the screen gets a copy. */
    val tags: LiveData<List<TagsObject>> = tagsRepository.allTags.map { it.data.orEmpty().toList() }

    /** @param old the tag before editing, or null when it is a new one */
    fun saveTag(old: TagsObject?, new: TagsObject) {
        if (old == new) return
        if (old != null && old.tagName != new.tagName) removeTag(old)
        tagsRepository.addTag(new)
    }

    fun removeTag(tag: TagsObject) = tagsRepository.deleteTag(tag)
}
