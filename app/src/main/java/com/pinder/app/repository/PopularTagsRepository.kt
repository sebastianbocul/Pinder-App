package com.pinder.app.repository

import com.pinder.app.models.PopularTagsObject
import com.pinder.app.persistance.PopularTagsFirebase
import com.pinder.app.util.Resource
import kotlinx.coroutines.flow.StateFlow

class PopularTagsRepository(private val popularTagsFirebase: PopularTagsFirebase) {
    val allPopularTags: StateFlow<Resource<List<PopularTagsObject>>?> get() = popularTagsFirebase.allPopularTags
}
