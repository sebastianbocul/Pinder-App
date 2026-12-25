package com.pinder.app.cards

import com.pinder.app.tags.TagsObject

/** Somebody who may be shown on a card, before it is known whether we suit each other. */
data class Person(
        val id: String,
        val name: String,
        /** "default" when the user has no picture. */
        val profileImageUrl: String,
        val images: List<String>,
        val sex: String?,
        val dateOfBirth: String,
        val latitude: Double,
        val longitude: Double,
        val locality: String,
        val description: String,
        val tags: List<TagsObject>
)
