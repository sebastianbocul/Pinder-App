package com.pinder.app.cards

import com.firebase.geofire.GeoFireUtils
import com.firebase.geofire.GeoLocation
import com.google.android.gms.maps.model.LatLng
import com.pinder.app.FakeFirebase
import com.pinder.app.FakePreferences
import com.pinder.app.common.Resource.Status
import com.pinder.app.location.LocationRepository
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class FirebaseCardsRepositoryTest {
    private val firebase = FakeFirebase("me")
    private val phone = FakePreferences()
    private val server = FakePeopleServer()
    private var myLocation: LatLng? = LatLng(52.23, 21.01)
    private val location = object : LocationRepository {
        override suspend fun findMe() = myLocation
    }
    private val cards = FirebaseCardsRepository(firebase.auth, firebase.database, { server.functions }, location, phone.preferences)
    private val status get() = cards.foundCards.value?.status
    private val shown get() = cards.foundCards.value?.data.orEmpty().map { it.userId }

    @BeforeEach
    fun setup() = person("me", "Female")

    @AfterEach
    fun tearDown() = firebase.close()

    @Test
    fun peopleWithMyTag_areShown_andIAmNot() {
        person("adam")
        person("ewa", "Female")
        search()
        assertEquals(Status.SUCCESS, status)
        assertEquals(listOf("adam", "ewa"), shown)
    }

    @Test
    fun withOneTagInUse_othersAreIgnored() {
        person("adam")
        person("ewa", "Female")
        for (id in listOf("me", "ewa")) firebase.set("Users/$id/tags/default", firebase.get("Users/me/tags/date"))
        val cards = FirebaseCardsRepository(firebase.auth, firebase.database, { server.functions }, location, phone.preferences, onlyTag = "default")
        runBlocking { cards.search() }
        assertEquals(listOf("ewa"), cards.foundCards.value?.data.orEmpty().map { it.userId })
        // It only holds the preferences, so it is not shown
        assertEquals("", cards.foundCards.value?.data!!.single().tags)
    }

    @Test
    fun serverSearch_isUsedOnlyWhenItIsTurnedOn() {
        person("adam")
        server.answer(mapOf("people" to listOf(FakePeopleServer.person("ewa")), "next" to null))
        search()
        assertEquals(listOf("adam"), shown)
        assertEquals(0, server.questions.size)

        firebase.set("Settings/searchOnServer", true)
        runBlocking { cards.search(again = true) }
        assertEquals(listOf("ewa"), shown)
        assertEquals(false, cards.hasMore.value)
    }

    @Test
    fun failureOfTheServer_isShown_andTheNextSearchIsNotSkipped() {
        firebase.set("Settings/searchOnServer", true)
        server.fail()
        search()
        assertEquals(Status.ERROR, status)

        server.answer(mapOf("people" to listOf(FakePeopleServer.person("ewa")), "next" to null))
        search()
        assertEquals(listOf("ewa"), shown)
    }

    @Test
    fun repeatedSearch_findsNewPeople_onlyWhenItIsAskedFor() {
        person("adam")
        search()
        person("ewa", "Female")
        search()
        assertEquals(listOf("adam"), shown)
        runBlocking { cards.search(again = true) }
        assertEquals(listOf("adam", "ewa"), shown)
    }

    @Test
    fun peopleOutOfRange_areNotShown() {
        person("adam", latitude = 53.0)
        person("ewa", latitude = 53.3)
        search()
        assertEquals(listOf("adam"), shown)
    }

    @Test
    fun anyDistance_findsPeopleOnOtherContinents() {
        firebase.set("Users/me/tags/date/maxDistance", "100000")
        person("adam", latitude = -33.9, longitude = 151.2)
        firebase.set("Users/adam/tags/date/maxDistance", "100000")
        person("ewa", latitude = 40.7, longitude = -74.0)
        firebase.set("Users/ewa/tags/date/maxDistance", "100000")
        search()
        assertEquals(listOf("adam", "ewa"), shown)
    }

    @Test
    fun brokenLocations_areSkipped() {
        person("adam")
        firebase.set("Geofire/ewa/g", firebase.get("Geofire/adam/g"))
        firebase.set("Geofire/ola/g", firebase.get("Geofire/adam/g"))
        firebase.set("Geofire/ola/l", listOf(1000.0, "x"))
        search()
        assertEquals(listOf("adam"), shown)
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
    fun blockedPeople_neverSeeEachOther() {
        person("iBlocked")
        firebase.set("Users/me/connections/blocked/iBlocked", true)
        person("blockedMe")
        firebase.set("Users/blockedMe/connections/blocked/me", true)
        for (id in listOf("iBlocked", "blockedMe")) {
            search()
            assertEquals(emptyList<String>(), shown)
            // Also when they liked me before
            firebase.set("Users/me/connections/yes/$id", true)
            runBlocking { cards.search(again = true) }
            assertEquals(emptyList<String>(), shown)
        }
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
        person("adam")
        // The second one is nearer, so the order is not by distance
        for ((key, value) in mapOf("gender" to "Any", "minAge" to "18", "maxAge" to "99", "maxDistance" to "30")) {
            firebase.set("Users/me/tags/music/$key", value)
        }
        search()
        person("ewa")
        search()
        assertEquals(listOf("adam"), shown)

        firebase.set("Users/me/tags/date/maxDistance", "200")
        search()
        assertEquals(listOf("adam", "ewa"), shown)
    }

    @Test
    fun locationNeverKnown_nobodyIsSearchedFor() {
        myLocation = null
        search()
        assertNull(status)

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
        firebase.denyReading("Geofire")
        search()
        assertEquals(Status.ERROR, status)
        assertEquals(listOf("adam"), shown)

        firebase.allowReading()
        search()
        assertEquals(Status.SUCCESS, status)
    }

    @Test
    fun tagsThatCannotBeRead_startNoSearch() {
        firebase.denyReading("Users/me/tags")
        search()
        assertNull(status)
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

    @Test
    fun manyPeople_areLoadedInParts() {
        repeat(45) { person("p$it") }
        search()
        assertEquals(20, shown.size)
        assertEquals(true, cards.hasMore.value)
        loadMore()
        assertEquals(40, shown.size)
        loadMore()
        assertEquals(45, shown.toSet().size)
        assertEquals(45, shown.size)
        loadMore()
        assertEquals(false, cards.hasMore.value)
        loadMore()
        assertEquals(45, shown.size)
    }

    @Test
    fun whenNobodyNearFits_fartherOnesAreFoundAtOnce() {
        repeat(30) {
            person("old$it")
            firebase.set("Users/old$it/dateOfBirth", "01/01/1900")
        }
        person("adam", latitude = 53.0)
        search()
        assertEquals(listOf("adam"), shown)
        assertEquals(false, cards.hasMore.value)
    }

    @Test
    fun nearestPeople_areLoadedFirst() {
        phone.values["sortByDistance"] = "true"
        repeat(25) { person("far$it", latitude = 52.1) }
        person("near", latitude = 52.23, longitude = 21.01)
        search()
        assertEquals("near", shown.first())
        assertEquals(20, shown.size)
    }

    @Test
    fun changedOrder_startsTheSearchAgain() {
        person("adam")
        search()
        person("ewa")
        phone.values["sortByDistance"] = "true"
        search()
        assertEquals(setOf("adam", "ewa"), shown.toSet())
    }

    @Test
    fun whenMoreCannotBeLoaded_foundPeopleStay() {
        repeat(20) { person("p$it") }
        search()
        firebase.denyReading("Geofire")
        loadMore()
        assertEquals(Status.ERROR, status)
        assertEquals(20, shown.size)
        assertEquals(false, cards.hasMore.value)
    }

    @Test
    fun beforeTheSearch_thereIsNothingToLoad() {
        loadMore()
        assertNull(status)
    }

    private fun loadMore() = runBlocking { cards.loadMore() }

    private fun search() = runBlocking { cards.search() }

    private fun person(id: String, sex: String = "Male", latitude: Double = 52.2, longitude: Double = 21.0) {
        firebase.set("Users/$id", mapOf(
                "name" to id,
                "sex" to sex,
                "dateOfBirth" to "01/01/1995",
                "location" to mapOf("latitude" to latitude, "longitude" to longitude),
                "tags" to mapOf("date" to mapOf("gender" to "Any", "minAge" to "18", "maxAge" to "99", "maxDistance" to "100"))))
        firebase.set("Geofire/$id", mapOf(
                "g" to GeoFireUtils.getGeoHashForLocation(GeoLocation(latitude, longitude)),
                "l" to listOf(latitude, longitude)))
    }
}
