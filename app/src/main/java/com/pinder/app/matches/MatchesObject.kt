package com.pinder.app.matches

/**
 * @param lastMessage null when nobody has written yet
 * @param sortId grows with time, also between chats
 */
data class MatchesObject(
        val userId: String,
        val name: String,
        val profileImageUrl: String,
        val lastMessage: String?,
        val isCreatedByMe: Boolean,
        val sortId: String,
        val mutualTags: List<String>
)
