package com.pinder.app.chat

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.Query
import com.pinder.app.common.ChildListener
import com.pinder.app.common.Resource
import com.pinder.app.common.readOnce
import com.pinder.app.common.text
import java.util.Collections
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** For each user, and then for each chat, the last message they have seen. Only they can read it. */
internal const val LAST_READ = "LastRead"

class FirebaseChatRepository(private val auth: FirebaseAuth, private val database: DatabaseReference) : ChatRepository {
    private val messages = ArrayList<ChatObject>()
    private val readOnlyMessages: List<ChatObject> = Collections.unmodifiableList(messages)
    private val conversation = MutableStateFlow<Resource<List<ChatObject>>?>(null)
    private val currentUserId get() = auth.currentUser!!.uid
    private var chatReference: DatabaseReference? = null
    private var followed: Query? = null
    private var messagesListener: ChildEventListener? = null

    /** The key of the oldest loaded message, or null when there is nothing older. */
    private var oldest: String? = null
    private var isLoadingOlder = false
    private var toMessage: (DataSnapshot) -> ChatObject? = { null }
    private var stopped = false
    private var lastRead: String? = null

    override fun getMessages(matchId: String, matchImageUrl: String?, myImageUrl: String?): StateFlow<Resource<List<ChatObject>>?> {
        conversation.value = Resource.loading(readOnlyMessages)
        val userId = currentUserId
        // Asks the server: matches remembered on the phone can be older than this one, e.g. after opening a notification
        database.child("Users").child(userId).child("connections").child("matches").child(matchId).child("ChatId").get()
                .addOnFailureListener { conversation.value = Resource.error(it.message.orEmpty(), readOnlyMessages) }
                .addOnSuccessListener { chatId ->
                    if (stopped) return@addOnSuccessListener
                    if (chatId.exists()) {
                        conversation.value = Resource.success(readOnlyMessages)
                        toMessage = { toChatObject(it, userId, matchImageUrl, myImageUrl) }
                        loadNewest(database.child("Chat").child(chatId.value.toString()))
                    } else {
                        conversation.value = Resource.emptydata(readOnlyMessages)
                    }
                }
        return conversation
    }

    override fun sendMessage(text: String) {
        chatReference?.push()?.setValue(mapOf("createdByUser" to currentUserId, "text" to text))
    }

    override fun markAsRead() {
        val chatId = chatReference?.key ?: return
        val newest = messages.filterNot { it.currentUser }.maxOfOrNull { it.id } ?: return
        if (newest == lastRead) return
        lastRead = newest
        database.child(LAST_READ).child(currentUserId).child(chatId).setValue(newest)
    }

    fun stop() {
        stopped = true
        messagesListener?.let { followed?.removeEventListener(it) }
        messagesListener = null
    }

    /** Only finds out where to start. Then the listener gives these messages and all the next ones. */
    private fun loadNewest(chat: DatabaseReference) {
        chatReference = chat
        chat.limitToLast(PAGE).readOnce(onRefused = ::onRefused) { newest ->
            if (stopped) return@readOnce
            val first = newest.children.firstOrNull()?.key
            oldest = first.takeIf { newest.childrenCount >= PAGE }
            // A short chat is followed whole, because a phone with a wrong clock can give a new message an old key
            follow(chat, if (oldest == null) chat else chat.orderByKey().startAt(first))
        }
    }

    private fun follow(chat: DatabaseReference, query: Query) {
        followed = query
        messagesListener = query.addChildEventListener(object : ChildListener() {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                messages += toMessage(snapshot) ?: return
                conversation.value = Resource.success(readOnlyMessages)
            }

            override fun onChildRemoved(snapshot: DataSnapshot) = checkIfChatStillExists(chat)

            override fun onCancelled(error: DatabaseError) = onRefused(error)
        })
    }

    override fun loadOlder() {
        val chat = chatReference ?: return
        val end = oldest ?: return
        if (isLoadingOlder) return
        isLoadingOlder = true
        chat.orderByKey().endBefore(end).limitToLast(PAGE).readOnce(onRefused = { isLoadingOlder = false }) { older ->
            isLoadingOlder = false
            // Removed in the meantime
            if (stopped || conversation.value?.status != Resource.Status.SUCCESS) return@readOnce
            oldest = older.children.firstOrNull()?.key.takeIf { older.childrenCount >= PAGE }
            messages.addAll(0, older.children.mapNotNull(toMessage))
            conversation.value = Resource.success(readOnlyMessages)
        }
    }

    private fun onRefused(error: DatabaseError) {
        // After unmatching the database no longer lets anyone read the chat
        if (!stopped && error.code == DatabaseError.PERMISSION_DENIED) {
            conversation.value = Resource.emptydata(readOnlyMessages)
        }
    }

    private fun checkIfChatStillExists(chat: DatabaseReference) = chat.limitToLast(1).readOnce(onRefused = ::onRefused) {
        if (!stopped && !it.exists()) conversation.value = Resource.emptydata(readOnlyMessages)
    }

    companion object {
        /** How many messages are loaded at once. */
        internal const val PAGE = 50

        /** Returns null when the message is incomplete. */
        @JvmStatic
        fun toChatObject(snapshot: DataSnapshot, currentUserId: String, matchImageUrl: String?, myImageUrl: String?): ChatObject? {
            val text = snapshot.text("text") ?: return null
            val author = snapshot.text("createdByUser") ?: return null
            val isMine = author == currentUserId
            return ChatObject(text, isMine, if (isMine) myImageUrl else matchImageUrl, snapshot.key!!, PushId.time(snapshot.key!!))
        }
    }
}
