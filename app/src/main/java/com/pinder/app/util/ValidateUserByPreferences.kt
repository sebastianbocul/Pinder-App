package com.pinder.app.util

import com.google.android.gms.maps.model.LatLng
import com.google.firebase.database.DataSnapshot
import com.pinder.app.models.Card
import com.pinder.app.models.TagsObject

object ValidateUserByPreferences {
    /**
     * @param myInfo my "age" and "sex"
     * @return a card with the tags for which both sides' preferences match, or null when there are
     * none or the user's data is incomplete
     */
    @JvmStatic
    fun validateUserByPreferences(user: DataSnapshot, likesMe: Boolean, myLocation: LatLng, myTags: List<TagsObject>, myInfo: Map<String, String>): Card? {
        return try {
            val dateOfBirth = user.requireText("dateOfBirth")
            val age = StringDateToAge().stringDateToAge(dateOfBirth)
            val myAge = myInfo.getValue("age").toInt()
            val mySex = myInfo["sex"]
            val location = user.child("location")
            val distance = CalculateDistance.distance(myLocation.latitude, myLocation.longitude,
                    location.requireText("latitude").toDouble(), location.requireText("longitude").toDouble())
            val mutualTags = user.child("tags").children.flatMap { theirTag ->
                myTags.filter { myTag ->
                    theirTag.key == myTag.tagName &&
                            suitsMe(myTag, user, age, distance) &&
                            suitsThem(theirTag, mySex, myAge, distance)
                }.map { it.tagName }
            }
            if (mutualTags.isEmpty()) return null
            Card(
                    userId = user.key!!,
                    name = user.requireText("name"),
                    profileImageUrl = user.text("profileImageUrl") ?: "default",
                    images = user.child("images").children.mapNotNull { it.text("uri") },
                    gender = user.text("sex") ?: "",
                    dateOfBirth = dateOfBirth,
                    tags = mutualTags.joinToString("") { "#$it " },
                    mutualTagsMap = mutualTags.associateWith { true },
                    distance = distance,
                    location = location.text("locality") ?: "",
                    likesMe = likesMe,
                    description = user.text("description") ?: "")
        } catch (e: Exception) {
            // Accounts with missing or broken data are not shown
            null
        }
    }

    private fun suitsMe(myTag: TagsObject, user: DataSnapshot, age: Int, distance: Double) =
            (myTag.gender == "Any" || myTag.gender == user.requireText("sex")) &&
                    age in myTag.ageMin.toInt()..myTag.ageMax.toInt() &&
                    distance <= myTag.distance.toDouble()

    private fun suitsThem(theirTag: DataSnapshot, mySex: String?, myAge: Int, distance: Double): Boolean {
        val gender = theirTag.requireText("gender")
        return (gender == "Any" || gender == mySex) &&
                myAge in theirTag.requireText("minAge").toInt()..theirTag.requireText("maxAge").toInt() &&
                distance <= theirTag.requireText("maxDistance").toDouble()
    }

    private fun DataSnapshot.text(key: String): String? = child(key).value?.toString()

    private fun DataSnapshot.requireText(key: String): String = requireNotNull(text(key)) { "$key is missing" }
}
