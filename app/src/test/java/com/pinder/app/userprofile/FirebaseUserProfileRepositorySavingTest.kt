package com.pinder.app.userprofile

import com.pinder.app.FakeFirebase
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class FirebaseUserProfileRepositorySavingTest {
    private val firebase = FakeFirebase("me")
    private val profiles = FirebaseUserProfileRepository(firebase.database, "me")

    @BeforeEach
    fun setup() {
        firebase.set("Users/adam/name", "Adam")
        firebase.set("Users/adam/images/0/uri", "uri-a")
        firebase.set("Users/adam/images/1/uri", "uri-b")
        firebase.set("Users/adam/connections/matches/me/ChatId", "chat1")
        firebase.set("Users/me/connections/matches/adam/ChatId", "chat1")
        firebase.set("Users/me/connections/matches/adam/mutualTags/bike", true)
        firebase.set("Users/me/connections/yes/adam", true)
        firebase.set("Users/me/tags/music/gender", "Any")
        firebase.set("Chat/chat1/m1/text", "Hi")
        firebase.set("Chat/chat2/m1/text", "Other")
    }

    @AfterEach
    fun tearDown() {
        firebase.close()
    }

    @Test
    fun match_isShownWithImagesAndMutualTags() {
        val adam = profiles.getProfile("adam").value
        assertEquals(listOf("uri-a", "uri-b"), adam!!.images)
        assertEquals(listOf("bike"), adam!!.tags)
        assertEquals(true, profiles.isMatch("adam").value)
        assertEquals(false, profiles.isMatch("ewa").value)
    }

    @Test
    fun ownProfile_showsOwnTags() {
        assertEquals("me", profiles.currentUserId)
        assertEquals(listOf("music"), profiles.getProfile("me").value!!.tags)
    }

    @Test
    fun unmatching_removesOnlyThisChat_andHidesBothFromEachOther() {
        profiles.unmatch("adam")

        assertEquals(false, profiles.isMatch("adam").value)
        assertFalse(firebase.exists("Users/adam/connections/matches"))
        assertFalse(firebase.exists("Chat/chat1"))
        assertEquals("Other", firebase.get("Chat/chat2/m1/text"))
        assertEquals(true, firebase.get("Users/me/connections/nope/adam"))
        assertEquals(true, firebase.get("Users/adam/connections/nope/me"))
    }

    @Test
    fun blocking_removesTheMatch_andIsRemembered() {
        profiles.block("adam")

        assertFalse(firebase.exists("Users/adam/connections/matches"))
        assertFalse(firebase.exists("Chat/chat1"))
        assertEquals(true, firebase.get("Users/me/connections/blocked/adam"))
        assertEquals(null, firebase.get("Users/adam/connections/blocked"))
        // They would hide the person also after unblocking
        assertFalse(firebase.exists("Users/me/connections/nope"))
        assertFalse(firebase.exists("Users/adam/connections/nope"))
    }

    @Test
    fun strangers_canBeBlockedToo() {
        profiles.block("ewa")
        assertEquals(true, firebase.get("Users/me/connections/blocked/ewa"))
        assertEquals("Other", firebase.get("Chat/chat2/m1/text"))
    }
}
