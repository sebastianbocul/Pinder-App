package com.pinder.app.userprofile

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow

class UserProfileViewModel(private val userProfileRepository: UserProfileRepository) : ViewModel() {
    private var profile: StateFlow<UserProfile?>? = null
    private var isMatch: StateFlow<Boolean?>? = null

    val currentUserId: String get() = userProfileRepository.currentUserId

    /** Loads the profile once; later calls, e.g. after a rotation, return the same data. */
    fun getProfile(userId: String): StateFlow<UserProfile?> =
            profile ?: userProfileRepository.getProfile(userId).also { profile = it }

    fun isMatch(userId: String): StateFlow<Boolean?> =
            isMatch ?: userProfileRepository.isMatch(userId).also { isMatch = it }

    fun unmatch(userId: String) = userProfileRepository.unmatch(userId)
}
