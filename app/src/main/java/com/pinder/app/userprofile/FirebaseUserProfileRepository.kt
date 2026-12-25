package com.pinder.app.userprofile

import android.util.Log
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseReference
import com.pinder.app.common.readOnce
import com.pinder.app.common.text
import com.pinder.app.location.CalculateDistance
import com.pinder.app.tags.PREFERENCES_TAG
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Reads only the fields the profile screen shows, never the whole list of users. */
class FirebaseUserProfileRepository(private val databaseReference: DatabaseReference, override val currentUserId: String) : UserProfileRepository {
    override fun getProfile(userId: String): StateFlow<UserProfile?> {
        val user = "Users/$userId/"
        val me = "Users/$currentUserId/"
        val tags = if (userId == currentUserId) me + "tags" else me + "connections/matches/$userId/mutualTags"
        // A set, because some paths are the same when I look at my own profile
        val paths = setOf(user + "name", user + "sex", user + "dateOfBirth", user + "description", user + "images",
                user + "location/locality", user + "location/latitude", user + "location/longitude",
                me + "location/latitude", me + "location/longitude", tags)
        val profile = MutableStateFlow<UserProfile?>(null)
        val values = HashMap<String, DataSnapshot?>()

        fun text(path: String) = values[path]?.value?.toString().orEmpty()
        fun number(path: String) = (values[path]?.value as? Number)?.toDouble()
        fun children(path: String) = values[path]?.children ?: emptyList()
        for (path in paths) {
            read(path) { snapshot ->
                values[path] = snapshot
                if (values.size < paths.size) return@read
                profile.value = UserProfile(
                        name = text(user + "name"),
                        gender = text(user + "sex"),
                        dateOfBirth = text(user + "dateOfBirth"),
                        locality = text(user + "location/locality"),
                        description = text(user + "description"),
                        distance = distance(number(me + "location/latitude"), number(me + "location/longitude"),
                                number(user + "location/latitude"), number(user + "location/longitude")),
                        tags = children(tags).mapNotNull { it.key } - PREFERENCES_TAG,
                        images = children(user + "images").map { it.text("uri").orEmpty() })
            }
        }
        return profile
    }

    override fun isMatch(userId: String): StateFlow<Boolean?> {
        val isMatch = MutableStateFlow<Boolean?>(null)
        read("Users/$currentUserId/connections/matches/$userId") { isMatch.value = it != null && it.exists() }
        return isMatch
    }

    override fun unmatch(userId: String) =
            separateFrom(userId, mapOf("Users/$currentUserId/connections/nope/$userId" to true, "Users/$userId/connections/nope/$currentUserId" to true))

    /** Without dislikes, because a blocked person is hidden anyway, and should not be after unblocking. */
    override fun block(userId: String) = separateFrom(userId, mapOf("Users/$currentUserId/connections/blocked/$userId" to true))

    private fun separateFrom(userId: String, more: Map<String, Any>) {
        read("Users/$currentUserId/connections/matches/$userId/ChatId") { chatId ->
            databaseReference.updateChildren(removedMatch(currentUserId, userId, chatId?.value?.toString()) + more) { error, _ ->
                if (error != null) Log.e(TAG, "separateFrom: $error")
            }
        }
    }

    /** The snapshot is null when the value could not be read. */
    private fun read(path: String, onRead: (DataSnapshot?) -> Unit) =
            databaseReference.child(path).readOnce(onRefused = { onRead(null) }, onRead = onRead)

    companion object {
        private const val TAG = "UserProfileRepository"

        @JvmStatic
        fun removedMatch(currentUserId: String, userId: String, chatId: String?): Map<String, Any?> {
            val updates = HashMap<String, Any?>()
            if (chatId != null) {
                updates["Chat/$chatId"] = null
                updates["ChatMembers/$chatId"] = null
            }
            for ((one, other) in listOf(currentUserId to userId, userId to currentUserId)) {
                val connections = "Users/$one/connections/"
                updates[connections + "matches/$other"] = null
                updates[connections + "yes/$other"] = null
            }
            return updates
        }

        private fun distance(myLatitude: Double?, myLongitude: Double?, latitude: Double?, longitude: Double?): Double? {
            if (myLatitude == null || myLongitude == null || latitude == null || longitude == null) return null
            return CalculateDistance.distance(myLatitude, myLongitude, latitude, longitude)
        }
    }
}
