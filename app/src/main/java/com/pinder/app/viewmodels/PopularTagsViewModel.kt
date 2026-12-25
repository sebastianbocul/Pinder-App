package com.pinder.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import com.pinder.app.models.PopularTagsObject
import com.pinder.app.repository.PopularTagsRepository

class PopularTagsViewModel(popularTagsRepository: PopularTagsRepository) : ViewModel() {
    /** All tags, from the most popular one. */
    val tags: LiveData<List<PopularTagsObject>> =
            popularTagsRepository.allPopularTags.map { it.data.orEmpty().sortedByDescending { tag -> tag.tagPopularity } }
}
