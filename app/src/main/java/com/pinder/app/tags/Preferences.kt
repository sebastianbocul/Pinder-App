package com.pinder.app.tags

import java.io.Serializable

/** Everybody gets this tag at the registration. It holds the preferences, and is never shown as a tag. */
const val PREFERENCES_TAG = "default"

const val ANY_GENDER = "Any"

/**
 * Whom I am looking for. Nobody sees me either when I do not fit theirs.
 *
 * @param distance in kilometers, or null when it does not matter
 */
data class Preferences(val gender: String = ANY_GENDER, val ageMin: Int = MIN_AGE, val ageMax: Int = MAX_AGE, val distance: Int? = null) : Serializable {
    fun toTag(name: String = PREFERENCES_TAG) = TagsObject(name, gender, "$ageMin", "$ageMax", distance?.toString() ?: ANY_DISTANCE)

    companion object {
        const val MIN_AGE = 18
        const val MAX_AGE = 99
        /** A longer one means any. */
        const val MAX_DISTANCE = 1000
        /** In the order in which they are shown. */
        val GENDERS = listOf("Male", "Female", ANY_GENDER)

        fun from(tag: TagsObject) = Preferences(tag.gender, tag.ageMin.toIntOrNull() ?: MIN_AGE, tag.ageMax.toIntOrNull() ?: MAX_AGE,
                tag.distance.toDoubleOrNull()?.toInt()?.takeIf { it < MAX_DISTANCE })
    }
}
