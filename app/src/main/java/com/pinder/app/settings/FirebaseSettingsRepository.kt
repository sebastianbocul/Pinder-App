package com.pinder.app.settings

import android.content.SharedPreferences
import androidx.core.content.edit
import com.firebase.geofire.GeoFire
import com.firebase.geofire.GeoLocation
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseReference
import com.pinder.app.common.Resource
import com.pinder.app.common.readOnce
import com.pinder.app.common.text
import com.pinder.app.location.ApproximateLocation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** @param preferences where the search for people looks first */
class FirebaseSettingsRepository(
        private val auth: FirebaseAuth,
        private val database: DatabaseReference,
        private val preferences: SharedPreferences) : SettingsRepository {
    private val _date = MutableStateFlow<Resource<String>?>(null)
    private val _showMyLocation = MutableStateFlow<Resource<Boolean>?>(null)
    private val _sortByDistance = MutableStateFlow<Resource<Boolean>?>(null)
    private val currentUserId get() = auth.currentUser!!.uid

    override val date: StateFlow<Resource<String>?> get() = _date
    override val showMyLocation: StateFlow<Resource<Boolean>?> get() = _showMyLocation
    override val sortByDistance: StateFlow<Resource<Boolean>?> get() = _sortByDistance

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

    override fun setDate(date: String) = save("dateOfBirth", date, _date)

    override fun setSortByDistance(sort: Boolean) {
        preferences.edit { putString("sortByDistance", sort.toString()) }
        save("sortByDistance", sort, _sortByDistance)
    }

    override fun setShowMyLocation(show: Boolean) = save("showMyLocation", show, _showMyLocation)

    private fun <T> save(key: String, value: T, shown: MutableStateFlow<Resource<T>?>) {
        shown.value = Resource.success(value)
        database.child("Users").child(currentUserId).child(key).setValue(value)
    }

    override fun restartMatches() {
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

    override fun addMissingGeofireLocations() = database.child("Users").readOnce { users ->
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
}
