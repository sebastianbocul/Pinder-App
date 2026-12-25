package com.pinder.app.models

data class MatchesObject(
        val userId: String,
        val name: String,
        val profileImageUrl: String,
        var lastMessage: String,
        var isCreatedByMe: Boolean,
        var sortId: String,
        val mutualTags: List<String>
)
