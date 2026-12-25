package com.pinder.app.repository

import com.pinder.app.models.PopularTagsObject
import com.pinder.app.util.Resource
import kotlinx.coroutines.flow.StateFlow

interface PopularTagsRepository {
    /** All tags with the number of people who use them. */
    val allPopularTags: StateFlow<Resource<List<PopularTagsObject>>?>
}
