package com.pinder.app.models

data class MapUser(
        val userId: String,
        val name: String,
        /** "default" when the user has no picture. */
        val profileImageUrl: String,
        val latitude: Double,
        val longitude: Double,
        /** Whether matches can see this user on their maps. */
        val showsLocation: Boolean
)
