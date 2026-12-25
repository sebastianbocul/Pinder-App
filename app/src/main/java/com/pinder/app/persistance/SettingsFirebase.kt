package com.pinder.app.persistance

import android.util.Log
import com.firebase.geofire.GeoFire
import com.firebase.geofire.GeoLocation
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.TaskCompletionSource
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import com.pinder.app.util.ApproximateLocation
import com.pinder.app.util.Resource
import com.pinder.app.util.readOnce
import com.pinder.app.util.text
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SettingsFirebase {
    private val _date = MutableStateFlow<Resource<String>?>(null)
    private val _showMyLocation = MutableStateFlow<Resource<Boolean>?>(null)
    private val _sortByDistance = MutableStateFlow<Resource<Boolean>?>(null)
    private val _accountDeletion = MutableStateFlow<Resource<Boolean>?>(null)
    private val database get() = FirebaseDatabase.getInstance().reference
    private val currentUserId get() = FirebaseAuth.getInstance().currentUser!!.uid

    val date: StateFlow<Resource<String>?> get() = _date
    val showMyLocation: StateFlow<Resource<Boolean>?> get() = _showMyLocation
    val sortByDistance: StateFlow<Resource<Boolean>?> get() = _sortByDistance

    /** Loading while the account is being deleted, success when it is gone. Null when nothing happens. */
    val accountDeletion: StateFlow<Resource<Boolean>?> get() = _accountDeletion

    init {
        loadSettings()
    }

    private fun loadSettings() {
        val userReference = database.child("Users").child(currentUserId)
        userReference.readOnce { user ->
            if (!user.exists()) return@readOnce

            fun read(key: String, default: Any): String = user.text(key) ?: run {
                userReference.child(key).setValue(default)
                default.toString()
            }
            _date.value = Resource.success(read("dateOfBirth", "01/01/2000"))
            _showMyLocation.value = Resource.success(read("showMyLocation", false).toBoolean())
            _sortByDistance.value = Resource.success(read("sortByDistance", false).toBoolean())
        }
    }

    fun setDate(date: String) = save("dateOfBirth", date, _date)

    fun setSortByDistance(sort: Boolean) = save("sortByDistance", sort, _sortByDistance)

    fun setShowMyLocation(show: Boolean) = save("showMyLocation", show, _showMyLocation)

    private fun <T> save(key: String, value: T, shown: MutableStateFlow<Resource<T>?>) {
        shown.value = Resource.success(value)
        database.child("Users").child(currentUserId).child(key).setValue(value)
    }

    /**
     * Deletes the user's data and then the account. Once the account is gone the app has no access
     * to the data any more, so the order matters.
     */
    fun deleteAccount() {
        _accountDeletion.value = Resource.loading(null)
        val user = FirebaseAuth.getInstance().currentUser!!
        user.getIdToken(true)
                .onSuccessTask { token ->
                    // Firebase deletes only accounts that signed in recently. Check it before any data is removed
                    if (!isSignInRecent(token.authTimestamp, token.issuedAtTimestamp)) {
                        throw FirebaseAuthRecentLoginRequiredException("ERROR_REQUIRES_RECENT_LOGIN", "Sign in again")
                    }
                    deleteImages(user.uid)
                }
                .onSuccessTask { deleteDatabaseData(user.uid) }
                .onSuccessTask { user.delete() }
                .addOnSuccessListener { _accountDeletion.value = Resource.success(true) }
                .addOnFailureListener {
                    Log.e(TAG, "deleteAccount: ", it)
                    _accountDeletion.value = Resource.error(
                            if (it is FirebaseAuthRecentLoginRequiredException) "Due to safety reasons please re-login and try again"
                            else "Account could not be deleted. Check your internet connection and try again", null)
                }
    }

    private fun deleteImages(userId: String): Task<Void> =
            FirebaseStorage.getInstance().reference.child("images").child(userId).listAll()
                    .onSuccessTask { images -> Tasks.whenAll(images.items.map { it.delete() }) }

    private fun deleteDatabaseData(userId: String): Task<Void> {
        val result = TaskCompletionSource<Void>()
        database.child("Users").child(userId).readOnce(onRefused = { result.setException(it.toException()) }) { user ->
            val tags = user.child("tags").children.mapNotNull { it.key }
            val chatIds = user.child("connections").child("matches").children.associate { it.key!! to it.text("ChatId") }
            database.updateChildren(accountDeletionUpdates(userId, tags, chatIds)) { error, _ ->
                if (error == null) result.setResult(null) else result.setException(error.toException())
            }
        }
        return result.task
    }

    /** Forgets everyone's matches with me and their answers to me. */
    fun restartMatches() {
        val userId = currentUserId
        // Everyone who can be matched has a location. Locations can be read only as a search
        database.child("Geofire").orderByChild("g").startAt("").readOnce { locations ->
            val updates = HashMap<String, Any?>()
            for (otherId in locations.children.mapNotNull { it.key } - userId) {
                updates["Users/$userId/connections/matches/$otherId"] = null
                for (connection in listOf("matches", "yes", "nope")) {
                    updates["Users/$otherId/connections/$connection/$userId"] = null
                }
            }
            database.updateChildren(updates)
        }
    }

    fun closeAccountDeletionError() {
        _accountDeletion.value = null
    }

    fun signOut() = FirebaseAuth.getInstance().signOut()

    /** Debug helper for accounts created before GeoFire was used. The draft database rules do not allow it. */
    fun addMissingGeofireLocations() = database.child("Users").readOnce { users ->
        users.children.forEach(::addMissingGeofireLocation)
    }

    private fun addMissingGeofireLocation(user: DataSnapshot) {
        val userId = user.key ?: return
        val latitude = user.child("location").text("latitude") ?: return
        val longitude = user.child("location").text("longitude") ?: return
        val area = ApproximateLocation.round(latitude.toDouble(), longitude.toDouble())
        val locations = database.child("Geofire")
        locations.child(userId).readOnce {
            if (!it.exists()) GeoFire(locations).setLocation(userId, GeoLocation(area.latitude, area.longitude)) { _, _ -> }
        }
    }

    companion object {
        private const val TAG = "SettingsFirebase"

        /** Firebase allows 5 minutes. One is left for deleting the data. */
        @JvmStatic
        fun isSignInRecent(signInSeconds: Long, nowSeconds: Long) = nowSeconds - signInSeconds < 4 * 60

        /** @param chatIds chat id, which may be null, for the id of each match */
        @JvmStatic
        fun accountDeletionUpdates(userId: String, tags: List<String>, chatIds: Map<String, String?>): Map<String, Any?> {
            val deleted = mutableListOf("Users/$userId", "Geofire/$userId", "Tokens/$userId")
            tags.mapTo(deleted) { "Tags/$it/$userId" }
            for ((matchId, chatId) in chatIds) {
                deleted += "Users/$matchId/connections/matches/$userId"
                deleted += "Users/$matchId/connections/yes/$userId"
                if (chatId != null) {
                    deleted += "Chat/$chatId"
                    deleted += "ChatMembers/$chatId"
                }
            }
            return deleted.associateWith { null }
        }
    }
}
