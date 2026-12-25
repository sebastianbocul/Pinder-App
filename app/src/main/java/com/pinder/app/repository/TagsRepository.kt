package com.pinder.app.repository

import com.pinder.app.models.TagsObject
import com.pinder.app.util.Resource
import kotlinx.coroutines.flow.StateFlow

interface TagsRepository {
    /** My tags. */
    val allTags: StateFlow<Resource<List<TagsObject>>?>

    fun addTag(tag: TagsObject)

    fun deleteTag(tag: TagsObject)
}
