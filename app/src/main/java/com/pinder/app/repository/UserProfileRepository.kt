package com.pinder.app.repository

import com.pinder.app.models.UserProfile
import kotlinx.coroutines.flow.StateFlow

interface UserProfileRepository {
    val currentUserId: String

    fun getProfile(userId: String): StateFlow<UserProfile?>

    fun isMatch(userId: String): StateFlow<Boolean?>

    /** Removes the match and its chat for both users, and keeps them from being shown to each other again. */
    fun unmatch(userId: String)
}
