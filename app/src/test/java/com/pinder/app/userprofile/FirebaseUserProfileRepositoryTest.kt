package com.pinder.app.userprofile

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseReference
import com.pinder.app.FakeFirebase
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when` as whenever

class FirebaseUserProfileRepositoryTest {
    private val database = mutableMapOf<String, Any?>()
    private val readPaths = mutableSetOf<String>()
    private val firebase = FirebaseUserProfileRepository(database(), "me")

    @Test
    fun profile_isBuiltFromItsFields() {
        database["Users/adam/name"] = "Adam"
        database["Users/adam/location/latitude"] = 52
        database["Users/adam/location/longitude"] = 21.0
        database["Users/me/location/latitude"] = 53.0
        database["Users/me/location/longitude"] = 21.0

        val profile = firebase.getProfile("adam").value
        assertEquals("Adam", profile!!.name)
        assertEquals("", profile!!.description)
        assertEquals(111.0, profile!!.distance!!, 1.0)
    }

    @Test
    fun profileWithoutLocation_hasNoDistance() {
        database["Users/adam/name"] = "Adam"

        assertNull(firebase.getProfile("adam").value!!.distance)
    }

    @Test
    fun ownProfile_isLoaded() {
        database["Users/me/name"] = "Ania"

        assertEquals("Ania", firebase.getProfile("me").value!!.name)
    }

    @Test
    fun wholeUsers_areNeverRead() {
        firebase.getProfile("adam")
        firebase.isMatch("adam")

        assertFalse(readPaths.isEmpty())
        for (path in readPaths) {
            assertTrue(path.split("/").size >= 3, path)
            assertFalse(path.startsWith("Users/adam/connections"), path)
        }
    }

    @Test
    fun unmatch_removesMatchAndChatForBothUsers() {
        val expected = mutableMapOf<String, Any?>()
        expected["Chat/chat1"] = null
        expected["ChatMembers/chat1"] = null
        expected["Users/me/connections/matches/adam"] = null
        expected["Users/me/connections/yes/adam"] = null
        expected["Users/me/connections/nope/adam"] = true
        expected["Users/adam/connections/matches/me"] = null
        expected["Users/adam/connections/yes/me"] = null
        expected["Users/adam/connections/nope/me"] = true

        assertEquals(expected, FirebaseUserProfileRepository.unmatchUpdates("me", "adam", "chat1"))
    }

    @Test
    fun unmatch_withoutChatId_neverTouchesAllChats() {
        assertTrue(FirebaseUserProfileRepository.unmatchUpdates("me", "adam", null).keys
                .none { path -> path.startsWith("Chat") })
    }

    private fun database(): DatabaseReference {
        val root = mock(DatabaseReference::class.java)
        whenever(root.child(anyString())).thenAnswer { call ->
            val path = call.getArgument<String>(0)
            val reference = mock(DatabaseReference::class.java)
            whenever(reference.get()).thenAnswer {
                readPaths.add(path)
                val snapshot = mock(DataSnapshot::class.java)
                whenever(snapshot.value).thenReturn(database.get(path))
                whenever(snapshot.exists()).thenReturn(database.containsKey(path))
                whenever(snapshot.children).thenReturn(emptyList())
                FakeFirebase.done(snapshot)
            }
            reference
        }
        return root
    }
}
