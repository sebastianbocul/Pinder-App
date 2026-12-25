package com.pinder.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.ViewModel
import com.pinder.app.models.PopularTagsObject
import com.pinder.app.repository.PopularTagsRepository
import com.pinder.app.util.Resource

class PopularTagsViewModel(private val popularTagsRepository: PopularTagsRepository) : ViewModel() {
    fun getAllPopularTags(): LiveData<Resource<List<PopularTagsObject>>> {
        val sorted = MediatorLiveData<Resource<List<PopularTagsObject>>>()
        sorted.addSource(popularTagsRepository.allPopularTags) {
            val tags = it?.data
            val loaded = it?.status == Resource.Status.SUCCESS || it?.status == Resource.Status.LOADING
            sorted.postValue(if (loaded && tags != null) Resource.success(sortCollection(tags)) else it)
        }
        return sorted
    }

    companion object {
        /** Starts from the most popular tag. */
        @JvmStatic
        fun sortCollection(tags: List<PopularTagsObject>): List<PopularTagsObject> = tags.sortedByDescending { it.tagPopularity }
    }
}
