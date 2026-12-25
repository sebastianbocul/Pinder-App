package com.pinder.app.cards

import com.pinder.app.FakeFirebase
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class FirebaseLikesRepositoryTest {
    private val firebase = FakeFirebase("me")
    private val likes = FirebaseLikesRepository(firebase.auth, firebase.database)
    private val adam = Card("adam", "Adam", "default", emptyList(), "Male", "01/01/1995", "#date ",
            mapOf("date" to true), 1.0, "", true, "")

    @AfterEach
    fun tearDown() {
        firebase.close()
    }

    @Test
    fun like_isSavedAtTheOtherPerson() {
        likes.like(adam)

        assertEquals(true, firebase.get("Users/adam/connections/yes/me"))
        assertNull(likes.newMatch.value)
        assertNull(firebase.get("ChatMembers"))
    }

    @Test
    fun mutualLike_isAMatchForBoth() {
        firebase.set("Users/me/connections/yes/adam", true)
        likes.like(adam)

        assertSame(adam, likes.newMatch.value!!.getContentIfNotHandled())
        val chatId = firebase.get("Users/me/connections/matches/adam/ChatId")
        assertEquals(chatId, firebase.get("Users/adam/connections/matches/me/ChatId"))
        assertEquals(true, firebase.get("Users/adam/connections/matches/me/mutualTags/date"))
        assertEquals(setOf("me", "adam"), ((firebase.get("ChatMembers/$chatId") as Map<*, *>)).keys)
    }

    @Test
    fun likeThatCannotBeChecked_isNoMatch() {
        firebase.denyReading("Users/me/connections/yes/adam")
        likes.like(adam)

        assertEquals(true, firebase.get("Users/adam/connections/yes/me"))
        assertNull(likes.newMatch.value)
    }

    @Test
    fun dislike_isSavedAtTheOtherPerson() {
        likes.dislike(adam)
        assertEquals(true, firebase.get("Users/adam/connections/nope/me"))
        likes.undoDislike(adam)
        assertEquals(null, firebase.get("Users/adam/connections/nope"))
    }

    @Test
    fun match_isSavedForBothUsersTogetherWithChatMembers() {
        val updates: Map<String, Any?> = FirebaseLikesRepository.matchUpdates("me", "adam", "chat1", mapOf("bike" to true))

        assertEquals(setOf("ChatMembers/chat1",
                "Users/me/connections/matches/adam", "Users/adam/connections/matches/me"), updates.keys)
        val match: Map<*, *> = (updates.get("Users/me/connections/matches/adam") as Map<*, *>)
        assertEquals("chat1", match.get("ChatId"))
        assertEquals(mapOf("bike" to true), match.get("mutualTags"))
    }
}
