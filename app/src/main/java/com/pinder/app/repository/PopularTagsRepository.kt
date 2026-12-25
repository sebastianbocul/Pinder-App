package com.pinder.app.repository

import androidx.lifecycle.LiveData
import com.pinder.app.models.PopularTagsObject
import com.pinder.app.persistance.PopularTagsFirebase
import com.pinder.app.util.Resource

class PopularTagsRepository(private val popularTagsFirebase: PopularTagsFirebase) {
    val allPopularTags: LiveData<Resource<List<PopularTagsObject>>> get() = popularTagsFirebase.allPopularTags
}
