package com.pinder.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.pinder.app.models.UserProfile
import com.pinder.app.repository.UserProfileRepository

class UserProfileViewModel(private val userProfileRepository: UserProfileRepository) : ViewModel() {
    private var profile: LiveData<UserProfile>? = null
    private var isMatch: LiveData<Boolean>? = null

    val currentUserId: String get() = userProfileRepository.currentUserId

    /** Loads the profile once; later calls, e.g. after a rotation, return the same data. */
    fun getProfile(userId: String): LiveData<UserProfile> =
            profile ?: userProfileRepository.getProfile(userId).also { profile = it }

    fun isMatch(userId: String): LiveData<Boolean> =
            isMatch ?: userProfileRepository.isMatch(userId).also { isMatch = it }

    fun unmatch(userId: String) = userProfileRepository.unmatch(userId)
}
