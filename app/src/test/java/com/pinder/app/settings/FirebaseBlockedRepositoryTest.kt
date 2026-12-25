package com.pinder.app.settings

import com.pinder.app.FakeFirebase
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FirebaseBlockedRepositoryTest {
    private val firebase = FakeFirebase("me")
    private val repository = FirebaseBlockedRepository(firebase.auth, firebase.database)

    @AfterEach
    fun tearDown() = firebase.close()

    @Test
    fun blockedPeople_areSortedByName_alsoThoseWithoutAnAccount() {
        for (id in listOf("tom", "adam", "gone")) firebase.set("Users/me/connections/blocked/$id", true)
        firebase.set("Users/tom/name", "Tom")
        firebase.set("Users/tom/profileImageUrl", "tom.jpg")
        firebase.set("Users/adam/name", "adam")
        firebase.set("Users/other/name", "Other")
        assertEquals(listOf(BlockedPerson("gone", null, null), BlockedPerson("adam", "adam", null), BlockedPerson("tom", "Tom", "tom.jpg")), load())
    }

    @Test
    fun nobodyBlocked_isNotAFailure() {
        assertEquals(emptyList<BlockedPerson>(), load())
        firebase.denyReading("Users/me/connections/blocked")
        assertNull(load())
    }

    @Test
    fun unblocking_alsoTakesBackMyDislike_butNotTheirs() {
        firebase.set("Users/me/connections/blocked/adam", true)
        firebase.set("Users/me/connections/blocked/tom", true)
        firebase.set("Users/me/connections/nope/adam", true)
        firebase.set("Users/adam/connections/nope/me", true)
        firebase.set("Users/adam/connections/nope/ewa", true)
        assertTrue(runBlocking { repository.unblock("adam") })
        assertEquals(mapOf("tom" to true), firebase.get("Users/me/connections/blocked"))
        assertEquals(mapOf("ewa" to true), firebase.get("Users/adam/connections/nope"))
        assertEquals(mapOf("adam" to true), firebase.get("Users/me/connections/nope"))
    }

    @Test
    fun refusedUnblocking_isReported() {
        firebase.set("Users/me/connections/blocked/adam", true)
        firebase.denyWriting()
        assertFalse(runBlocking { repository.unblock("adam") })
    }

    private fun load() = runBlocking { repository.load() }
}
