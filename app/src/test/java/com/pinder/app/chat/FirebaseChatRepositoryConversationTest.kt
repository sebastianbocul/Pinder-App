package com.pinder.app.chat

import com.pinder.app.FakeFirebase
import com.pinder.app.common.Resource
import kotlinx.coroutines.flow.StateFlow
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class FirebaseChatRepositoryConversationTest {
    private val firebase = FakeFirebase("me")
    private val chat = FirebaseChatRepository(firebase.auth, firebase.database)

    @BeforeEach
    fun setup() {
        firebase.set("Users/me/connections/matches/adam/ChatId", "chat1")
        firebase.set("Chat/chat1/m1", message("adam", "Hello"))
    }

    @AfterEach
    fun tearDown() {
        firebase.close()
    }

    @Test
    fun messages_areLoadedAndFollowed() {
        val messages: StateFlow<Resource<List<ChatObject>>?> = open()
        firebase.set("Chat/chat1/m2", message("me", "Hi"))

        assertEquals(Resource.Status.SUCCESS, messages.value!!.status)
        assertEquals(listOf("Hello", "Hi"), texts(messages))
    }

    @Test
    fun newChat_isReadyWithoutMessages() {
        firebase.set("Chat/chat1", null)
        val messages: StateFlow<Resource<List<ChatObject>>?> = open()

        assertEquals(Resource.Status.SUCCESS, messages.value!!.status)
        assertEquals(emptyList<Any>(), texts(messages))
    }

    @Test
    fun sentMessage_isSavedWithItsAuthor_andShown() {
        val messages: StateFlow<Resource<List<ChatObject>>?> = open()
        chat.sendMessage("How are you?")

        assertEquals(message("me", "How are you?"), firebase.get("Chat/chat1/pushed1"))
        assertEquals(listOf("Hello", "How are you?"), texts(messages))
    }

    @Test
    fun someoneWhoIsNotAMatch_hasNoChat() {
        val messages: StateFlow<Resource<List<ChatObject>>?> = chat.getMessages("ewa", "theirs", "mine")
        assertEquals(Resource.Status.EMPTY, messages.value!!.status)
    }

    @Test
    fun newMatchUnknownToThePhone_hasAChat() {
        firebase.rememberOnPhone("Users/me/connections/matches/adam/ChatId", null)

        val messages: StateFlow<Resource<List<ChatObject>>?> = open()
        assertEquals(Resource.Status.SUCCESS, messages.value!!.status)
        assertEquals(listOf("Hello"), texts(messages))
    }

    @Test
    fun unmatching_closesTheOpenChat() {
        val messages: StateFlow<Resource<List<ChatObject>>?> = open()
        firebase.set("Chat/chat1", null)
        assertEquals(Resource.Status.EMPTY, messages.value!!.status)
    }

    @Test
    fun chatThatMayNotBeRead_countsAsNoMatch() {
        firebase.denyReading("Chat/chat1")
        assertEquals(Resource.Status.EMPTY, open().value!!.status)
    }

    @Test
    fun whenTheMatchCannotBeRead_thereIsAnError() {
        firebase.denyReading("Users/me")
        val messages: StateFlow<Resource<List<ChatObject>>?> = open()

        assertEquals(Resource.Status.ERROR, messages.value!!.status)
        assertEquals("Permission denied", messages.value!!.message)
    }

    @Test
    fun closedChat_noLongerListens() {
        val messages: StateFlow<Resource<List<ChatObject>>?> = open()
        chat.stop()
        firebase.set("Chat/chat1/m2", message("me", "Hi"))

        assertEquals(0, firebase.activeListeners)
        assertEquals(listOf("Hello"), texts(messages))
    }

    private fun open(): StateFlow<Resource<List<ChatObject>>?> {
        return chat.getMessages("adam", "theirs", "mine")
    }

    private fun texts(messages: StateFlow<Resource<List<ChatObject>>?>): List<String> {
        return messages.value!!.data!!.map { it.message }
    }

    private fun message(author: String, text: String): Map<String, Any?> {
        val message = mutableMapOf<String, Any?>()
        message["createdByUser"] = author
        message["text"] = text
        return message
    }
}
