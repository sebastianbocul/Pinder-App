package com.pinder.app.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Card(
        val userId: String,
        val name: String,
        /** "default" when the user has no picture. */
        val profileImageUrl: String,
        val images: List<String>,
        val gender: String,
        val dateOfBirth: String,
        val tags: String,
        val mutualTagsMap: Map<String, Boolean>,
        val distance: Double,
        val location: String,
        val likesMe: Boolean,
        val description: String
) : Parcelable
