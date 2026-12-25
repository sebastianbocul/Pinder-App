package com.pinder.app.tags

import com.pinder.app.common.Resource
import kotlinx.coroutines.flow.StateFlow

interface PopularTagsRepository {
    /** All tags with the number of people who use them. */
    val allPopularTags: StateFlow<Resource<List<PopularTagsObject>>?>
}
