package com.pinder.app.persistance

import com.firebase.geofire.GeoFire
import com.firebase.geofire.GeoLocation
import com.firebase.geofire.GeoQuery
import com.firebase.geofire.GeoQueryEventListener
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.database.DatabaseError
import com.pinder.app.FakeFirebase
import com.pinder.app.FakePreferences
import com.pinder.app.repository.LocationRepository
import com.pinder.app.util.Resource.Status
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyDouble
import org.mockito.MockedConstruction
import org.mockito.Mockito.doAnswer
import org.mockito.Mockito.mock
import org.mockito.Mockito.mockConstruction
import org.mockito.Mockito.`when`

class FirebaseCardsRepositoryTest {
    private val firebase = FakeFirebase("me")
    private val phone = FakePreferences()
    private var myLocation: LatLng? = LatLng(52.23, 21.01)
    private val location = object : LocationRepository {
        override suspend fun findMe() = myLocation
    }
    private val cards = FirebaseCardsRepository(firebase.auth, firebase.database, location, phone.preferences)
    private val searchedDistances = ArrayList<Double>()
    private var searchFails = false
    private lateinit var geoFire: MockedConstruction<GeoFire>
    private val status get() = cards.foundCards.value?.status
    private val shown get() = cards.foundCards.value?.data.orEmpty().map { it.userId }

    @BeforeEach
    fun setup() {
        // Everyone in the database is near
        geoFire = mockConstruction(GeoFire::class.java) { mock, _ ->
            `when`(mock.queryAtLocation(any(), anyDouble())).thenAnswer {
                searchedDistances += it.getArgument<Double>(1)
                everyone()
            }
        }
        person("me", "Female")
    }

    @AfterEach
    fun tearDown() {
        geoFire.close()
        firebase.close()
    }

    @Test
    fun peopleWithMyTag_areShown_andIAmNot() {
        person("adam")
        person("ewa", "Female")
        search()
        assertEquals(Status.SUCCESS, status)
        assertEquals(listOf("adam", "ewa"), shown)
        assertEquals(listOf(100.0), searchedDistances)
    }

    @Test
    fun peopleISwipedAlready_areNotShown() {
        person("liked")
        firebase.set("Users/liked/connections/yes/me", true)
        person("disliked")
        firebase.set("Users/disliked/connections/nope/me", true)
        person("adam")
        search()
        assertEquals(listOf("adam"), shown)
    }

    @Test
    fun someoneWhoLikesMe_isShownOnce() {
        person("adam")
        firebase.set("Users/me/connections/yes/adam", true)
        search()
        assertEquals(listOf("adam"), shown)
        assertEquals(true, cards.foundCards.value?.data?.single()?.likesMe)
    }

    @Test
    fun someoneWhoLikesMe_isHidden_whenMatchedOrDisliked() {
        person("matched")
        firebase.set("Users/me/connections/yes/matched", true)
        firebase.set("Users/me/connections/matches/matched/ChatId", "chat1")
        firebase.set("Users/matched/connections/yes/me", true)
        person("disliked")
        firebase.set("Users/me/connections/yes/disliked", true)
        firebase.set("Users/disliked/connections/nope/me", true)
        search()
        assertEquals(Status.SUCCESS, status)
        assertEquals(emptyList<String>(), shown)
    }

    @Test
    fun whenNobodyIsNear_theSearchStillEnds() {
        firebase.set("Geofire", null)
        search()
        assertEquals(Status.SUCCESS, status)
        assertEquals(emptyList<String>(), shown)
    }

    @Test
    fun withoutTags_thereIsNobodyToShow_untilOneIsAdded() {
        person("adam")
        firebase.set("Users/me/tags", null)
        search()
        assertEquals(Status.EMPTY, status)

        person("me", "Female")
        search()
        assertEquals(listOf("adam"), shown)
    }

    @Test
    fun unchangedTags_doNotLoadPeopleAgain() {
        // The second one is nearer, so the order is not by distance
        for ((key, value) in mapOf("gender" to "Any", "minAge" to "18", "maxAge" to "99", "maxDistance" to "30")) {
            firebase.set("Users/me/tags/music/$key", value)
        }
        search()
        search()
        assertEquals(listOf(100.0), searchedDistances)

        firebase.set("Users/me/tags/date/maxDistance", "200")
        search()
        assertEquals(listOf(100.0, 200.0), searchedDistances)
    }

    @Test
    fun locationNeverKnown_nobodyIsSearchedFor() {
        myLocation = null
        search()
        assertNull(status)
        assertEquals(emptyList<Double>(), searchedDistances)

        myLocation = LatLng(52.23, 21.01)
        search()
        assertEquals(Status.SUCCESS, status)
    }

    @Test
    fun sorting_isReadFromThePhone_andThenFromTheDatabase() {
        firebase.set("Users/me/sortByDistance", true)
        search()
        assertEquals(true, cards.nearestFirst.value)

        phone.values["sortByDistance"] = "false"
        search()
        assertEquals(false, cards.nearestFirst.value)
    }

    @Test
    fun peopleWhoCannotBeRead_areSkipped() {
        person("adam")
        person("ewa", "Female")
        person("ola", "Female")
        firebase.set("Users/me/connections/yes/ola", true)
        firebase.denyReading("Users/ewa")
        firebase.denyReading("Users/ola")
        search()
        assertEquals(Status.SUCCESS, status)
        assertEquals(listOf("adam"), shown)
    }

    @Test
    fun failedSearch_isReported_andTheNextOneTriesAgain() {
        person("adam")
        firebase.set("Users/me/connections/yes/adam", true)
        searchFails = true
        search()
        assertEquals(Status.ERROR, status)
        assertEquals(listOf("adam"), shown)

        searchFails = false
        search()
        assertEquals(Status.SUCCESS, status)
    }

    @Test
    fun tagsThatCannotBeRead_startNoSearch() {
        firebase.denyReading("Users/me/tags")
        search()
        assertNull(status)
        assertEquals(emptyList<Double>(), searchedDistances)
    }

    @Test
    fun incompleteAccounts_areNotShown() {
        for (field in listOf("name", "dateOfBirth", "location/latitude", "location/longitude", "tags")) {
            val id = "without" + field.substringAfterLast('/')
            person(id)
            firebase.set("Users/$id/$field", null)
        }
        person("adam")
        search()
        assertEquals(listOf("adam"), shown)
    }

    private fun search() = runBlocking { cards.search() }

    private fun person(id: String, sex: String = "Male") {
        firebase.set("Users/$id", mapOf(
                "name" to id,
                "sex" to sex,
                "dateOfBirth" to "01/01/1995",
                "location" to mapOf("latitude" to 52.2, "longitude" to 21.0),
                "tags" to mapOf("date" to mapOf("gender" to "Any", "minAge" to "18", "maxAge" to "99", "maxDistance" to "100"))))
        firebase.set("Geofire/$id/l", listOf(52.2, 21.0))
    }

    private fun everyone(): GeoQuery {
        val query = mock(GeoQuery::class.java)
        doAnswer {
            val listener = it.getArgument<GeoQueryEventListener>(0)
            if (searchFails) {
                listener.onGeoQueryError(mock(DatabaseError::class.java))
            } else {
                (firebase.get("Geofire") as Map<*, *>?).orEmpty().keys.sortedBy { id -> id.toString() }
                        .forEach { id -> listener.onKeyEntered(id.toString(), GeoLocation(52.2, 21.0)) }
                listener.onGeoQueryReady()
            }
        }.`when`(query).addGeoQueryEventListener(any())
        return query
    }
}
