package com.pinder.app.chat

import com.google.firebase.database.DataSnapshot
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when` as whenever

class FirebaseChatRepositoryTest {
    @Test
    fun myMessage_usesMyPicture() {
        val message = convert("Hi", "me")

        assertEquals("Hi", message!!.message)
        assertTrue(message!!.currentUser)
        assertEquals("myImage", message!!.profileImageUrl)
    }

    @Test
    fun messageFromMatch_usesTheirPicture() {
        val message = convert("Hello", "match")

        assertFalse(message!!.currentUser)
        assertEquals("matchImage", message!!.profileImageUrl)
    }

    @Test
    fun time_isReadFromTheKeyOfFirebase() {
        assertEquals(1_700_000_000_000, convert("Hi", "me")!!.sentAt)
        assertNull(PushId.time("m1"))
        assertNull(PushId.time("uitest-0123456789!!!"))
    }

    @Test
    fun incompleteMessage_isSkipped() {
        assertNull(convert(null, "me"))
        assertNull(convert("Hi", null))
    }

    private fun convert(text: String?, author: String?): ChatObject? {
        val textSnapshot = mock(DataSnapshot::class.java)
        whenever(textSnapshot.value).thenReturn(text)
        val authorSnapshot = mock(DataSnapshot::class.java)
        whenever(authorSnapshot.value).thenReturn(author)
        val message = mock(DataSnapshot::class.java)
        whenever(message.key).thenReturn("-NjEtLV-0123456789ab")
        whenever(message.child("text")).thenReturn(textSnapshot)
        whenever(message.child("createdByUser")).thenReturn(authorSnapshot)
        return FirebaseChatRepository.toChatObject(message, "me", "matchImage", "myImage")
    }
}
