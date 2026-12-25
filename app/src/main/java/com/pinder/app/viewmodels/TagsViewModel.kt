package com.pinder.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.pinder.app.models.TagsObject
import com.pinder.app.repository.TagsRepository
import com.pinder.app.util.Resource

class TagsViewModel(private val tagsRepository: TagsRepository) : ViewModel() {
    /** Where on the list the tag being removed is. */
    @JvmField
    var position = 0

    val allTags: LiveData<Resource<List<TagsObject>>> get() = tagsRepository.allTags

    fun addTag(tag: TagsObject) = tagsRepository.addTag(tag)

    fun removeTag(tag: TagsObject) = tagsRepository.deleteTag(tag)
}
