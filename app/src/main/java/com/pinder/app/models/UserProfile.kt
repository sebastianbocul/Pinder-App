package com.pinder.app.models

data class UserProfile(
        val name: String,
        val gender: String,
        /** Empty when unknown. */
        val dateOfBirth: String,
        val locality: String,
        val description: String,
        /** Kilometers from the current user, or null when one of the locations is unknown. */
        val distance: Double?,
        val tags: List<String>,
        val images: List<String>
)
