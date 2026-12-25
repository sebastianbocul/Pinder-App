package com.pinder.app.persistance

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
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
import com.pinder.app.models.SettingInfoObject
import com.pinder.app.util.ApproximateLocation
import com.pinder.app.util.Resource
import com.pinder.app.util.readOnce
import com.pinder.app.util.text

class SettingsFirebase {
    /** What the database contains, to save only what was changed. */
    private val saved = SettingInfoObject()
    private val dateLD = MutableLiveData<Resource<String>>()
    private val showMyLocationLD = MutableLiveData<Resource<Boolean>>()
    private val sortByDistanceLD = MutableLiveData<Resource<Boolean>>()
    private val logoutLD = MutableLiveData<Resource<Int>>()
    private val database get() = FirebaseDatabase.getInstance().reference
    private val currentUserId get() = FirebaseAuth.getInstance().currentUser!!.uid

    val date: LiveData<Resource<String>> get() = dateLD
    val showMyLocation: LiveData<Resource<Boolean>> get() = showMyLocationLD
    val sortByDistance: LiveData<Resource<Boolean>> get() = sortByDistanceLD
    val logoutLiveData: LiveData<Resource<Int>> get() = logoutLD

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
            saved.date = read("dateOfBirth", "01/01/2000")
            saved.showMyLocation = read("showMyLocation", false).toBoolean()
            saved.sortByDistance = read("sortByDistance", false).toBoolean()
            dateLD.postValue(Resource.success(saved.date))
            showMyLocationLD.postValue(Resource.success(saved.showMyLocation))
            sortByDistanceLD.postValue(Resource.success(saved.sortByDistance))
        }
    }

    fun setDate(date: String) {
        dateLD.value = Resource.success(date)
    }

    fun setSortByDistance(sort: Boolean) = sortByDistanceLD.postValue(Resource.success(sort))

    fun setShowMyLocation(show: Boolean) = showMyLocationLD.postValue(Resource.success(show))

    /** Saves changed settings. The flag is passed on to logoutLiveData. */
    fun updateMyDb(dateValid: Boolean, logoutFlag: Int) {
        val userReference = database.child("Users").child(currentUserId)
        val showMyLocation = showMyLocationLD.value?.data
        if (showMyLocation != null && showMyLocation != saved.showMyLocation) {
            userReference.child("showMyLocation").setValue(showMyLocation)
            saved.showMyLocation = showMyLocation
        }
        val sortByDistance = sortByDistanceLD.value?.data
        if (sortByDistance != null && sortByDistance != saved.sortByDistance) {
            userReference.child("sortByDistance").setValue(sortByDistance)
            saved.sortByDistance = sortByDistance
        }
        val date = dateLD.value?.data
        if (!dateValid) {
            // An unfinished date is not saved, but must not stop the user from signing out
            dateLD.value = Resource.success(saved.date)
        } else if (date != null && date != saved.date) {
            userReference.child("dateOfBirth").setValue(date)
            saved.date = date
        }
        logoutLD.postValue(Resource.success(logoutFlag))
    }

    /**
     * Deletes the user's data and then the account. Once the account is gone the app has no access
     * to the data any more, so the order matters.
     */
    fun deleteAccount() {
        logoutLD.value = Resource.loading(0)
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
                .addOnSuccessListener { logoutLD.value = Resource.success(1) }
                .addOnFailureListener {
                    Log.e(TAG, "deleteAccount: ", it)
                    logoutLD.value = Resource.error(
                            if (it is FirebaseAuthRecentLoginRequiredException) "Due to safety reasons please re-login and try again"
                            else "Account could not be deleted. Check your internet connection and try again", 0)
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
