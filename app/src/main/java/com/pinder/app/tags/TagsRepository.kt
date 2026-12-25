package com.pinder.app.tags

import com.pinder.app.common.Resource
import kotlinx.coroutines.flow.StateFlow

interface TagsRepository {
    /** My tags. */
    val allTags: StateFlow<Resource<List<TagsObject>>?>

    fun addTag(tag: TagsObject)

    fun deleteTag(tag: TagsObject)
}
