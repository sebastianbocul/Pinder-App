package com.pinder.app.repository

import androidx.lifecycle.LiveData
import com.pinder.app.models.UserProfile
import com.pinder.app.persistance.UserProfileFirebase

class UserProfileRepository(private val userProfileFirebase: UserProfileFirebase) {
    val currentUserId: String get() = userProfileFirebase.currentUserId

    fun getProfile(userId: String): LiveData<UserProfile> = userProfileFirebase.getProfile(userId)

    fun isMatch(userId: String): LiveData<Boolean> = userProfileFirebase.isMatch(userId)

    fun unmatch(userId: String) = userProfileFirebase.unmatch(userId)
}
