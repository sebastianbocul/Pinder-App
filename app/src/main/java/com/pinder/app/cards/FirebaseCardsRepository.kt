package com.pinder.app.cards

import android.content.SharedPreferences
import android.util.Log
import com.firebase.geofire.GeoFireUtils
import com.firebase.geofire.GeoLocation
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseReference
import com.pinder.app.common.Resource
import com.pinder.app.common.read
import com.pinder.app.common.text
import com.pinder.app.common.toTag
import com.pinder.app.location.LocationRepository
import com.pinder.app.tags.TagsObject
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** @param onlyTag the only tag which people have to share, or null when any of them is enough */
class FirebaseCardsRepository(
        private val auth: FirebaseAuth,
        private val database: DatabaseReference,
        private val locationRepository: LocationRepository,
        private val preferences: SharedPreferences,
        private val onlyTag: String? = null) : CardsRepository {
    private val _foundCards = MutableStateFlow<Resource<List<Card>>?>(null)
    private val _nearestFirst = MutableStateFlow(false)
    private var myLocation: LatLng? = null

    /** Empty also after a failed search, so that the next one is not skipped. */
    private var searchedTags = emptyList<TagsObject>()
    private var running: Job? = null
    private val users get() = database.child("Users")
    private val currentUserId get() = auth.currentUser!!.uid

    override val foundCards: StateFlow<Resource<List<Card>>?> get() = _foundCards
    override val nearestFirst: StateFlow<Boolean> get() = _nearestFirst

    override suspend fun search(again: Boolean): Unit = coroutineScope {
        val location = myLocation ?: locationRepository.findMe() ?: return@coroutineScope
        myLocation = location
        val nearestFirst = async { readNearestFirst() }
        val tags = users.child(currentUserId).child("tags").read()?.children?.mapNotNull { it.toTag() }
                ?.map { it.copy(tagName = it.tagName.lowercase()) }
                ?.filter { onlyTag == null || it.tagName == onlyTag }
        _nearestFirst.value = nearestFirst.await()
        if (tags == null || !again && tags.isNotEmpty() && tags == searchedTags) return@coroutineScope
        running?.cancel()
        searchedTags = tags
        if (tags.isEmpty()) _foundCards.value = Resource.emptydata(emptyList())
        else running = launch { search(location, tags) }
    }

    /** The settings save it on the phone too. */
    private suspend fun readNearestFirst(): Boolean {
        val saved = preferences.getString("sortByDistance", null) ?: users.child(currentUserId).child("sortByDistance").read()?.value
        return saved.toString() == "true"
    }

    private suspend fun search(location: LatLng, tags: List<TagsObject>) {
        _foundCards.value = Resource.loading(emptyList())
        val myId = currentUserId
        val me = users.child(myId).read()
        val rules = MatchingRules(tags, me?.text("sex"), MatchingRules.ageOrNull(me?.text("dateOfBirth")), location)

        val connections = me?.child("connections")
        val whoLikesMe = connections?.child("yes")?.children?.mapNotNull { it.key }.orEmpty()
                .filterNot { connections!!.child("matches").hasChild(it) }
        val cards = readUsers(whoLikesMe)
                .filterNot { it.child("connections/nope").hasChild(myId) }
                .mapNotNull { user -> user.toPerson()?.let { rules.cardFor(it, likesMe = true) } }
        try {
            val near = findNear(location, tags.maxOf { it.distance.toDoubleOrNull() ?: 0.0 })
            val others = readUsers(near - myId - whoLikesMe.toSet())
                    .filterNot { it.child("connections/nope").hasChild(myId) || it.child("connections/yes").hasChild(myId) }
                    .mapNotNull { user -> user.toPerson()?.let { rules.cardFor(it, likesMe = false) } }
            _foundCards.value = Resource.success(cards + others)
        } catch (e: IOException) {
            Log.e(TAG, "search: ", e)
            searchedTags = emptyList()
            _foundCards.value = Resource.error(e.toString(), cards)
        }
    }

    /** All at the same time. Skips those who cannot be read. */
    private suspend fun readUsers(ids: List<String>): List<DataSnapshot> = coroutineScope {
        ids.map { async { users.child(it).read() } }.awaitAll().filterNotNull()
    }

    /** GeoFire's own search is not used, because it ends with what the phone remembers from the last time. */
    private suspend fun findNear(location: LatLng, kilometers: Double): List<String> = coroutineScope {
        val center = GeoLocation(location.latitude, location.longitude)
        val meters = kilometers * 1000
        val all = database.child("Geofire").orderByChild("g")
        // GeoFire leaves out half of the world when the distance is very big
        val areas = if (kilometers > BIGGEST_AREA) listOf(all.startAt(""))
        else GeoFireUtils.getGeoHashQueryBounds(center, meters).map { all.startAt(it.startHash).endAt(it.endHash) }
        areas.map { async { it.read() } }
                .awaitAll()
                .flatMap { it?.children ?: throw IOException("Locations cannot be read") }
                .filter { person -> person.geoLocation()?.let { GeoFireUtils.getDistanceBetween(it, center) <= meters } == true }
                .mapNotNull { it.key }
                .distinct()
    }

    private fun DataSnapshot.geoLocation(): GeoLocation? {
        val latitude = child("l").text("0")?.toDoubleOrNull() ?: return null
        val longitude = child("l").text("1")?.toDoubleOrNull() ?: return null
        return if (GeoLocation.coordinatesValid(latitude, longitude)) GeoLocation(latitude, longitude) else null
    }

    companion object {
        private const val TAG = "CardsRepository"

        /** The biggest distance in kilometers which can be chosen, apart from any. */
        private const val BIGGEST_AREA = 1000

        /** Returns null when the account is incomplete, and so it is not shown. */
        @JvmStatic
        internal fun DataSnapshot.toPerson(): Person? {
            val location = child("location")
            return Person(
                    id = key ?: return null,
                    name = text("name") ?: return null,
                    profileImageUrl = text("profileImageUrl") ?: "default",
                    images = child("images").children.mapNotNull { it.text("uri") },
                    sex = text("sex"),
                    dateOfBirth = text("dateOfBirth") ?: return null,
                    latitude = location.text("latitude")?.toDoubleOrNull() ?: return null,
                    longitude = location.text("longitude")?.toDoubleOrNull() ?: return null,
                    locality = location.text("locality").orEmpty(),
                    description = text("description").orEmpty(),
                    tags = child("tags").children.mapNotNull { it.toTag() })
        }
    }
}
