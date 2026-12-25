package com.pinder.app.matches

import com.pinder.app.FakeFirebase
import com.pinder.app.FakePreferences
import com.pinder.app.common.SharedPreferencesHelper
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class FirebaseMatchesRepositoryTest {
    private val firebase = FakeFirebase("me")
    private val phone = FakePreferences()

    @BeforeEach
    fun setup() {
        firebase.set("Users/me/profileImageUrl", "https://example.com/me.jpg")
        firebase.set("Users/adam/name", "Adam")
        firebase.set("Users/adam/profileImageUrl", "https://example.com/adam.jpg")
        match("adam", "chat1", "bike")
    }

    @AfterEach
    fun tearDown() {
        firebase.close()
    }

    @Test
    fun newMatch_hasNoMessages() {
        val adam = matches(load())[0]

        assertEquals("adam", adam.userId)
        assertEquals("Adam", adam.name)
        assertEquals("https://example.com/adam.jpg", adam.profileImageUrl)
        assertNull(adam.lastMessage)
        assertEquals("chat1", adam.sortId)
        assertEquals(listOf("bike"), adam.mutualTags)
        assertFalse(adam.isCreatedByMe)
    }

    @Test
    fun lastMessage_isShownAndSetsTheOrder() {
        val loaded = load()
        write("chat1", "m1", "adam", "Hello")
        assertEquals("Hello", matches(loaded)[0].lastMessage)
        assertFalse(matches(loaded)[0].isCreatedByMe)

        write("chat1", "m2", "me", "Hi")
        assertEquals(1, matches(loaded).size)
        assertEquals("Hi", matches(loaded)[0].lastMessage)
        assertEquals("m2", matches(loaded)[0].sortId)
        assertTrue(matches(loaded)[0].isCreatedByMe)
    }

    @Test
    fun profileRememberedFromBeforeTheMatch_doesNotHideMutualTags() {
        firebase.rememberOnPhone("Users/adam", mapOf("name" to "Adam"))
        assertEquals(listOf("bike"), matches(load())[0].mutualTags)
    }

    @Test
    fun longConversation_needsOneMessage() {
        for (i in 1..5) write("chat1", "m$i", "adam", "Hello $i")
        val loaded = load()
        assertEquals("Hello 5", matches(loaded)[0].lastMessage)
        write("chat1", "m6", "me", "Hi")
        assertEquals("Hi", matches(loaded)[0].lastMessage)
    }

    @Test
    fun nobodyMatched_givesAnEmptyList() {
        firebase.set("Users/me/connections", null)
        assertEquals(emptyList<Any>(), matches(load()))
    }

    @Test
    fun publishedList_isNotChangedLater() {
        val loaded = load()
        val before: List<MatchesObject> = matches(loaded)
        write("chat1", "m1", "adam", "Hello")

        assertNull(before[0].lastMessage)
        assertEquals("Hello", matches(loaded)[0].lastMessage)
    }

    @Test
    fun someoneMatchedLater_isAdded() {
        val loaded = load()
        firebase.set("Users/ewa/name", "Ewa")
        match("ewa", "chat2", "music")

        assertEquals(setOf("adam", "ewa"), ids(loaded))
    }

    @Test
    fun unmatchedUser_disappears() {
        firebase.set("Users/ewa/name", "Ewa")
        match("ewa", "chat2", "music")
        val loaded = load()
        firebase.set("Users/me/connections/matches/adam", null)

        assertEquals(setOf("ewa"), ids(loaded))
    }

    @Test
    fun deletedAccount_isNotShown() {
        firebase.set("Users/adam", null)
        assertEquals(emptyList<Any>(), matches(load()))
    }

    @Test
    fun myPicture_isKeptOnThePhoneForTheChat() {
        load()
        assertEquals("https://example.com/me.jpg", SharedPreferencesHelper.getCurrentProfilePicture(phone.context))
        firebase.set("Users/me/profileImageUrl", "default")
        assertEquals("default", SharedPreferencesHelper.getCurrentProfilePicture(phone.context))
    }

    @Test
    fun messageOfTheOtherPerson_isUnreadUntilItIsSeen() {
        val loaded = load()
        assertFalse(matches(loaded)[0].isUnread)
        write("chat1", "m1", "adam", "Hello")
        assertTrue(matches(loaded)[0].isUnread)

        firebase.set("LastRead/me/chat1", "m1")
        assertFalse(matches(loaded)[0].isUnread)
        write("chat1", "m2", "adam", "Are you there?")
        assertTrue(matches(loaded)[0].isUnread)
    }

    @Test
    fun myOwnMessage_isNeverUnread() {
        write("chat1", "m1", "adam", "Hello")
        write("chat1", "m2", "me", "Hi")
        assertFalse(matches(load())[0].isUnread)
    }

    @Test
    fun messagesReadBefore_areNotUnreadAfterOpeningTheApp() {
        write("chat1", "m1", "adam", "Hello")
        firebase.set("LastRead/me/chat1", "m1")
        assertFalse(matches(load())[0].isUnread)
    }

    @Test
    fun withoutAccessToWhatWasRead_matchesAreShownAnyway() {
        firebase.denyReading("LastRead")
        write("chat1", "m1", "adam", "Hello")
        assertTrue(matches(load())[0].isUnread)
    }

    private fun load(): FirebaseMatchesRepository {
        return FirebaseMatchesRepository(phone.context, firebase.auth, firebase.database)
    }

    private fun match(id: String, chatId: String, tag: String) {
        val match = mutableMapOf<String, Any?>()
        match["ChatId"] = chatId
        match["mutualTags"] = mapOf(tag to true)
        firebase.set("Users/$id/connections/matches/me", match)
        firebase.set("Users/me/connections/matches/$id", match)
    }

    private fun write(chatId: String, messageId: String, author: String, text: String) {
        val message = mutableMapOf<String, Any?>()
        message["createdByUser"] = author
        message["text"] = text
        firebase.set("Chat/$chatId/" + messageId, message)
    }

    private fun matches(loaded: FirebaseMatchesRepository): List<MatchesObject> {
        return loaded.matches.value!!
    }

    private fun ids(loaded: FirebaseMatchesRepository): Set<String> {
        return matches(loaded).map { it.userId }.toSet()
    }
}
