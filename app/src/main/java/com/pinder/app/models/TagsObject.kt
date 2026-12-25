package com.pinder.app.models

/** A tag with its preferences. The numbers are kept as text, the way they are in the database. */
data class TagsObject(
        val tagName: String,
        val gender: String,
        val ageMin: String,
        val ageMax: String,
        val distance: String
)
