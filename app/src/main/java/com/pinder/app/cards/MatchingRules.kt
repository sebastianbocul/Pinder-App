package com.pinder.app.cards

import com.google.android.gms.maps.model.LatLng
import com.pinder.app.common.StringDateToAge
import com.pinder.app.location.CalculateDistance
import com.pinder.app.tags.PREFERENCES_TAG
import com.pinder.app.tags.TagsObject

/**
 * Decides whom to show me: people with one of my tags, when each of us fits the preferences that
 * the other one saved with it.
 *
 * @param myAge null when unknown, and then I fit nobody's preferences
 */
class MatchingRules(private val myTags: List<TagsObject>, private val mySex: String?, private val myAge: Int?, private val myLocation: LatLng) {
    /** Returns null when the person should not be shown. */
    fun cardFor(person: Person, likesMe: Boolean): Card? {
        val age = ageOrNull(person.dateOfBirth) ?: return null
        val distance = CalculateDistance.distance(myLocation.latitude, myLocation.longitude, person.latitude, person.longitude)
        val mutualTags = person.tags.filter { theirs ->
            theirs.accepts(mySex, myAge, distance) && myTags.any { it.tagName == theirs.tagName && it.accepts(person.sex, age, distance) }
        }.map { it.tagName }
        if (mutualTags.isEmpty()) return null
        return Card(
                userId = person.id,
                name = person.name,
                profileImageUrl = person.profileImageUrl,
                images = person.images,
                gender = person.sex.orEmpty(),
                dateOfBirth = person.dateOfBirth,
                tags = (mutualTags - PREFERENCES_TAG).joinToString("") { "#$it " },
                mutualTagsMap = mutualTags.associateWith { true },
                distance = distance,
                location = person.locality,
                likesMe = likesMe,
                description = person.description)
    }

    /** A tag with something that is not a number accepts nobody. */
    private fun TagsObject.accepts(sex: String?, age: Int?, distance: Double): Boolean {
        val youngest = ageMin.toIntOrNull() ?: return false
        val oldest = ageMax.toIntOrNull() ?: return false
        val farthest = this.distance.toDoubleOrNull() ?: return false
        return (gender == "Any" || gender == sex) && age != null && age in youngest..oldest && distance <= farthest
    }

    companion object {
        /** Null when the date is missing or broken. */
        @JvmStatic
        fun ageOrNull(dateOfBirth: String?): Int? = try {
            dateOfBirth?.let { StringDateToAge().stringDateToAge(it) }
        } catch (e: RuntimeException) {
            null
        }
    }
}
