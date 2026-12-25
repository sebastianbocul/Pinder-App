package com.pinder.app.cards

import com.firebase.geofire.GeoFireUtils
import com.firebase.geofire.GeoLocation
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseReference
import com.pinder.app.common.read
import com.pinder.app.common.text
import com.pinder.app.common.toTag
import com.pinder.app.tags.TagsObject
import java.io.IOException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

/**
 * Reads other people's profiles and chooses them on the phone. Works without Cloud Functions.
 * The same search and rules are in functions/people.js, so change both.
 *
 * Looks farther and farther, and downloads profiles only until there are enough of cards.
 */
class PhonePeopleSearch(
        private val database: DatabaseReference,
        private val myId: String,
        private val location: LatLng,
        private val tags: List<TagsObject>,
        private val nearestFirst: Boolean) : PeopleSearch {
    private val users = database.child("Users")
    private val distances = tags.maxOf { it.distance.toDoubleOrNull() ?: 0.0 }.let { farthest -> ArrayDeque(DISTANCES.filter { it < farthest } + farthest) }

    /** People in the searched area whose profiles are not downloaded yet. */
    private val waiting = ArrayDeque<String>()

    /** People who are not looked for any more. */
    private val known = mutableSetOf(myId)
    private var rules: MatchingRules? = null
    override var cards = emptyList<Card>()
        private set
    override val hasMore get() = waiting.isNotEmpty() || distances.isNotEmpty()

    override suspend fun findMore() {
        val rules = rules ?: start()
        val enough = cards.size + ENOUGH
        while (cards.size < enough && hasMore) {
            if (waiting.isEmpty()) {
                waiting += findNear(distances.first()).filter(known::add)
                distances.removeFirst()
            } else {
                cards = cards + readUsers(List(minOf(READ_AT_ONCE, waiting.size)) { waiting.removeFirst() })
                        .filterNot { person -> listOf("nope", "yes", "blocked").any { person.child("connections/$it").hasChild(myId) } }
                        .mapNotNull { user -> user.toPerson()?.let { rules.cardFor(it, likesMe = false) } }
            }
        }
    }

    /** Finds those who like me. */
    private suspend fun start(): MatchingRules {
        val me = users.child(myId).read()
        val newRules = MatchingRules(tags, me?.text("sex"), MatchingRules.ageOrNull(me?.text("dateOfBirth")), location)
        rules = newRules
        val connections = me?.child("connections")
        val whoLikesMe = connections?.child("yes")?.children?.mapNotNull { it.key }.orEmpty()
                .filterNot { connections!!.child("matches").hasChild(it) }
        val blocked = connections?.child("blocked")?.children?.mapNotNull { it.key }.orEmpty()
        known += whoLikesMe + blocked
        cards = readUsers(whoLikesMe - blocked.toSet())
                .filterNot { it.child("connections/nope").hasChild(myId) || it.child("connections/blocked").hasChild(myId) }
                .mapNotNull { user -> user.toPerson()?.let { newRules.cardFor(it, likesMe = true) } }
        return newRules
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
    private suspend fun findNear(kilometers: Double): List<String> = coroutineScope {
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
                .let { near -> if (nearestFirst) near.sortedBy { it.second } else near }
                .map { it.first }
                .distinct()
    }

    private fun DataSnapshot.geoLocation(): GeoLocation? {
        val latitude = child("l").text("0")?.toDoubleOrNull() ?: return null
        val longitude = child("l").text("1")?.toDoubleOrNull() ?: return null
        return if (GeoLocation.coordinatesValid(latitude, longitude)) GeoLocation(latitude, longitude) else null
    }

    companion object {
        /** The biggest distance in kilometers which can be chosen, apart from any. */
        private const val BIGGEST_AREA = 1000

        /** Kilometers of the next searched areas. */
        private val DISTANCES = listOf(25.0, 100.0, 400.0, 1000.0)
        private const val ENOUGH = 10
        private const val READ_AT_ONCE = 20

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
