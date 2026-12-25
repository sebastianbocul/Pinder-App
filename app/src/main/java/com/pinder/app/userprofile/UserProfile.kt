package com.pinder.app.userprofile

import com.pinder.app.cards.Card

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

/** The cards already have everything that the profile shows. */
fun Card.toProfile() = UserProfile(name, gender, dateOfBirth, location, description, distance,
        tags = tags.split(" ").map { it.removePrefix("#") }.filter { it.isNotEmpty() },
        images = images)
