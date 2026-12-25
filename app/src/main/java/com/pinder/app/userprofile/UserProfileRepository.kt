package com.pinder.app.userprofile

import kotlinx.coroutines.flow.StateFlow

interface UserProfileRepository {
    val currentUserId: String

    fun getProfile(userId: String): StateFlow<UserProfile?>

    fun isMatch(userId: String): StateFlow<Boolean?>

    /** Removes the match and its chat for both users, and keeps them from being shown to each other again. */
    fun unmatch(userId: String)

    /** The same as [unmatch], but only I could take it back, and restarting matches does not do it. */
    fun block(userId: String)
}
