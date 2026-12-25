package com.pinder.app.persistance

import android.util.Log
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.pinder.app.models.MapUser
import com.pinder.app.repository.MapRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Reads only what the map shows: a few fields of the current user and of their matches.
 * The location of a match who hides it is never downloaded.
 */
class FirebaseMapRepository(private val usersReference: DatabaseReference, private val currentUserId: String) : MapRepository {
    private val _currentUser = MutableStateFlow<MapUser?>(null)
    private val _matches = MutableStateFlow<List<MapUser>?>(null)
    private val watchedMatches = LinkedHashMap<String, WatchedUser>()
    private var me: WatchedUser? = null
    private var matchesListener: FieldListener? = null

    override val currentUser: StateFlow<MapUser?> get() = _currentUser

    override val matches: StateFlow<List<MapUser>?> get() = _matches

    override fun start() {
        if (me != null) return
        // Set before it starts, because the first values can come at once
        WatchedUser(currentUserId, isCurrentUser = true).also {
            me = it
            it.start()
        }
        matchesListener = FieldListener(usersReference.child(currentUserId).child("connections/matches"), ::updateMatches)
    }

    fun stop() {
        me?.stop()
        matchesListener?.stop()
        watchedMatches.values.forEach { it.stop() }
        watchedMatches.clear()
    }

    private fun updateMatches(snapshot: DataSnapshot) {
        val ids = snapshot.children.mapNotNull { it.key }.toSet()
        for (removed in watchedMatches.keys - ids) {
            watchedMatches.remove(removed)?.stop()
        }
        for (added in ids - watchedMatches.keys) {
            val match = WatchedUser(added, isCurrentUser = false)
            watchedMatches[added] = match
            match.start()
        }
        publish()
    }

    private fun publish() {
        me?.toMapUser()?.let { _currentUser.value = it }
        _matches.value = watchedMatches.values.mapNotNull { it.toMapUser() }
    }

    private inner class WatchedUser(private val userId: String, private val isCurrentUser: Boolean) {
        private val reference = usersReference.child(userId)
        private val values = HashMap<String, Any?>()
        private val fieldListeners = ArrayList<FieldListener>()
        private var visibilityListener: FieldListener? = null
        private var showsLocation = false

        fun start() {
            if (isCurrentUser) listenToFields()
            visibilityListener = FieldListener(reference.child("showMyLocation")) {
                showsLocation = it.value?.toString() == "true"
                if (!isCurrentUser) {
                    if (showsLocation) listenToFields() else stopFields()
                }
                publish()
            }
        }

        fun stop() {
            visibilityListener?.stop()
            stopFields()
        }

        private fun listenToFields() {
            if (fieldListeners.isNotEmpty()) return
            for (field in SHOWN_FIELDS) {
                fieldListeners += FieldListener(reference.child(field)) {
                    values[field] = it.value
                    publish()
                }
            }
        }

        private fun stopFields() {
            fieldListeners.forEach { it.stop() }
            fieldListeners.clear()
            values.clear()
        }

        /** Returns null until everything needed for a marker is loaded. */
        fun toMapUser(): MapUser? {
            return MapUser(
                    userId = userId,
                    name = values[NAME]?.toString() ?: return null,
                    profileImageUrl = values[IMAGE]?.toString() ?: "default",
                    latitude = (values[LATITUDE] as? Number ?: return null).toDouble(),
                    longitude = (values[LONGITUDE] as? Number ?: return null).toDouble(),
                    showsLocation = showsLocation)
        }
    }

    private class FieldListener(private val reference: DatabaseReference, private val onValue: (DataSnapshot) -> Unit) : ValueEventListener {
        init {
            reference.addValueEventListener(this)
        }

        fun stop() = reference.removeEventListener(this)

        override fun onDataChange(snapshot: DataSnapshot) = onValue(snapshot)

        override fun onCancelled(error: DatabaseError) {
            Log.d(TAG, "onCancelled: $error")
        }
    }

    private companion object {
        const val TAG = "MapRepository"
        const val NAME = "name"
        const val IMAGE = "profileImageUrl"
        const val LATITUDE = "location/latitude"
        const val LONGITUDE = "location/longitude"
        val SHOWN_FIELDS = listOf(NAME, IMAGE, LATITUDE, LONGITUDE)
    }
}
