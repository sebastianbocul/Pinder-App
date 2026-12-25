package com.pinder.app.repository

import com.pinder.app.models.UserProfile
import com.pinder.app.persistance.UserProfileFirebase
import kotlinx.coroutines.flow.StateFlow

class UserProfileRepository(private val userProfileFirebase: UserProfileFirebase) {
    val currentUserId: String get() = userProfileFirebase.currentUserId

    fun getProfile(userId: String): StateFlow<UserProfile?> = userProfileFirebase.getProfile(userId)

    fun isMatch(userId: String): StateFlow<Boolean?> = userProfileFirebase.isMatch(userId)

    fun unmatch(userId: String) = userProfileFirebase.unmatch(userId)
}
