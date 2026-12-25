package com.pinder.app.repository

import com.pinder.app.models.TagsObject
import com.pinder.app.persistance.TagsFirebase
import com.pinder.app.util.Resource
import kotlinx.coroutines.flow.StateFlow

class TagsRepository(private val tagsFirebase: TagsFirebase) {
    val allTags: StateFlow<Resource<List<TagsObject>>?> get() = tagsFirebase.allTags

    fun addTag(tag: TagsObject) = tagsFirebase.addTag(tag)

    fun deleteTag(tag: TagsObject) = tagsFirebase.deleteTag(tag)
}
