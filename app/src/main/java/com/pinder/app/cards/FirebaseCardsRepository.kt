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
    private val _hasMore = MutableStateFlow(false)
    private val _nearestFirst = MutableStateFlow(false)
    private var myLocation: LatLng? = null

    /** Empty also after a failed search, so that the next one is not skipped. */
    private var searchedTags = emptyList<TagsObject>()
    private var search: Search? = null
    private var running: Job? = null
    private val users get() = database.child("Users")
    private val currentUserId get() = auth.currentUser!!.uid

    override val foundCards: StateFlow<Resource<List<Card>>?> get() = _foundCards
    override val hasMore: StateFlow<Boolean> get() = _hasMore
    override val nearestFirst: StateFlow<Boolean> get() = _nearestFirst

    override suspend fun search(again: Boolean): Unit = coroutineScope {
        val location = myLocation ?: locationRepository.findMe() ?: return@coroutineScope
        myLocation = location
        val nearestFirst = async { readNearestFirst() }
        val tags = users.child(currentUserId).child("tags").read()?.children?.mapNotNull { it.toTag() }
                ?.map { it.copy(tagName = it.tagName.lowercase()) }
                ?.filter { onlyTag == null || it.tagName == onlyTag }
        val hadNearestFirst = _nearestFirst.value
        _nearestFirst.value = nearestFirst.await()
        // The order decides who is downloaded first
        val isSame = tags == searchedTags && _nearestFirst.value == hadNearestFirst
        if (tags == null || !again && tags.isNotEmpty() && isSame) return@coroutineScope
        running?.cancel()
        searchedTags = tags
        search = null
        _hasMore.value = false
        if (tags.isEmpty()) _foundCards.value = Resource.emptydata(emptyList())
        else running = launch { start(location, tags) }
    }

    override suspend fun loadMore(): Unit = coroutineScope {
        while (running?.isActive == true) running?.join()
        val search = search ?: return@coroutineScope
        if (_hasMore.value) running = launch { load(search) }
    }

    /** The settings save it on the phone too. */
    private suspend fun readNearestFirst(): Boolean {
        val saved = preferences.getString("sortByDistance", null) ?: users.child(currentUserId).child("sortByDistance").read()?.value
        return saved.toString() == "true"
    }

    private suspend fun start(location: LatLng, tags: List<TagsObject>) {
        _foundCards.value = Resource.loading(emptyList())
        val myId = currentUserId
        val me = users.child(myId).read()
        val rules = MatchingRules(tags, me?.text("sex"), MatchingRules.ageOrNull(me?.text("dateOfBirth")), location)

        val connections = me?.child("connections")
        val whoLikesMe = connections?.child("yes")?.children?.mapNotNull { it.key }.orEmpty()
                .filterNot { connections!!.child("matches").hasChild(it) }
        val blocked = connections?.child("blocked")?.children?.mapNotNull { it.key }.orEmpty()
        val cards = readUsers(whoLikesMe - blocked.toSet())
                .filterNot { it.child("connections/nope").hasChild(myId) || it.child("connections/blocked").hasChild(myId) }
                .mapNotNull { user -> user.toPerson()?.let { rules.cardFor(it, likesMe = true) } }
        load(Search(location, tags.maxOf { it.distance.toDoubleOrNull() ?: 0.0 }, rules, whoLikesMe + blocked + myId, cards).also { search = it })
    }

    private suspend fun load(search: Search) {
        try {
            search.findMore()
            _hasMore.value = search.hasMore
            _foundCards.value = Resource.success(search.cards)
        } catch (e: IOException) {
            Log.e(TAG, "load: ", e)
            searchedTags = emptyList()
            _hasMore.value = false
            _foundCards.value = Resource.error(e.toString(), search.cards)
        }
    }

    /**
     * Looks farther and farther, and downloads profiles only until there are enough of cards.
     *
     * @param farthest in kilometers
     * @param known people who are not looked for
     */
    private inner class Search(private val location: LatLng, farthest: Double, private val rules: MatchingRules, known: List<String>, var cards: List<Card>) {
        private val myId = currentUserId
        private val known = known.toMutableSet()
        private val distances = ArrayDeque(DISTANCES.filter { it < farthest } + farthest)

        /** People in the searched area whose profiles are not downloaded yet. */
        private val waiting = ArrayDeque<String>()
        val hasMore get() = waiting.isNotEmpty() || distances.isNotEmpty()

        suspend fun findMore() {
            val enough = cards.size + ENOUGH
            while (cards.size < enough && hasMore) {
                if (waiting.isEmpty()) {
                    waiting += findNear(location, distances.first()).filter(known::add)
                    distances.removeFirst()
                } else {
                    cards = cards + readUsers(List(minOf(READ_AT_ONCE, waiting.size)) { waiting.removeFirst() })
                            .filterNot { person -> listOf("nope", "yes", "blocked").any { person.child("connections/$it").hasChild(myId) } }
                            .mapNotNull { user -> user.toPerson()?.let { rules.cardFor(it, likesMe = false) } }
                }
            }
        }
    }

    /** All at the same time. Skips those who cannot be read. */
    private suspend fun readUsers(ids: List<String>): List<DataSnapshot> = coroutineScope {
        ids.map { async { users.child(it).read() } }.awaitAll().filterNotNull()
    }

    /**
     * GeoFire's own search is not used, because it ends with what the phone remembers from the last time.
     *
     * @return user ids, from the nearest one when it was chosen in the settings
     */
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
                .mapNotNull { person -> person.geoLocation()?.let { person.key!! to GeoFireUtils.getDistanceBetween(it, center) } }
                .filter { (_, distance) -> distance <= meters }
                .let { near -> if (_nearestFirst.value) near.sortedBy { it.second } else near }
                .map { it.first }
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

        /** Kilometers of the next searched areas. */
        private val DISTANCES = listOf(25.0, 100.0, 400.0, 1000.0)
        internal const val ENOUGH = 10
        internal const val READ_AT_ONCE = 20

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
