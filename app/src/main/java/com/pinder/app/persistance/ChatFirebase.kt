package com.pinder.app.persistance

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.pinder.app.models.ChatObject
import com.pinder.app.util.ChildListener
import com.pinder.app.util.Resource
import com.pinder.app.util.readOnce
import com.pinder.app.util.text
import java.util.Collections

class ChatFirebase {
    private val messages = ArrayList<ChatObject>()
    private val readOnlyMessages: List<ChatObject> = Collections.unmodifiableList(messages)
    private val messagesLD = MutableLiveData<Resource<List<ChatObject>>>()
    private val currentUserId get() = FirebaseAuth.getInstance().currentUser!!.uid
    private var chatReference: DatabaseReference? = null
    private var messagesListener: ChildEventListener? = null
    private var stopped = false

    /**
     * LOADING until the conversation is found, then SUCCESS with every message so far.
     * EMPTY means the users are not (or no longer) a match.
     */
    fun getMessages(matchId: String, matchImageUrl: String?, myImageUrl: String?): LiveData<Resource<List<ChatObject>>> {
        messagesLD.value = Resource.loading(readOnlyMessages)
        val userId = currentUserId
        val database = FirebaseDatabase.getInstance().reference
        // Asks the server: matches remembered on the phone can be older than this one, e.g. after opening a notification
        database.child("Users").child(userId).child("connections").child("matches").child(matchId).child("ChatId").get()
                .addOnFailureListener { messagesLD.value = Resource.error(it.message.orEmpty(), readOnlyMessages) }
                .addOnSuccessListener { chatId ->
                    if (stopped) return@addOnSuccessListener
                    if (chatId.exists()) {
                        messagesLD.value = Resource.success(readOnlyMessages)
                        listenForMessages(database.child("Chat").child(chatId.value.toString()), userId, matchImageUrl, myImageUrl)
                    } else {
                        messagesLD.value = Resource.emptydata(readOnlyMessages)
                    }
                }
        return messagesLD
    }

    fun sendMessage(text: String) {
        chatReference?.push()?.setValue(mapOf("createdByUser" to currentUserId, "text" to text))
    }

    fun stop() {
        stopped = true
        messagesListener?.let { chatReference?.removeEventListener(it) }
        messagesListener = null
    }

    private fun listenForMessages(chat: DatabaseReference, userId: String, matchImageUrl: String?, myImageUrl: String?) {
        chatReference = chat
        messagesListener = chat.addChildEventListener(object : ChildListener() {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                messages += toChatObject(snapshot, userId, matchImageUrl, myImageUrl) ?: return
                messagesLD.value = Resource.success(readOnlyMessages)
            }

            override fun onChildRemoved(snapshot: DataSnapshot) = checkIfChatStillExists(chat)

            override fun onCancelled(error: DatabaseError) = onRefused(error)
        })
    }

    private fun onRefused(error: DatabaseError) {
        // After unmatching the database no longer lets anyone read the chat
        if (!stopped && error.code == DatabaseError.PERMISSION_DENIED) {
            messagesLD.value = Resource.emptydata(readOnlyMessages)
        }
    }

    private fun checkIfChatStillExists(chat: DatabaseReference) = chat.readOnce(onRefused = ::onRefused) {
        if (!stopped && !it.exists()) messagesLD.value = Resource.emptydata(readOnlyMessages)
    }

    companion object {
        /** Returns null when the message is incomplete. */
        @JvmStatic
        fun toChatObject(snapshot: DataSnapshot, currentUserId: String, matchImageUrl: String?, myImageUrl: String?): ChatObject? {
            val text = snapshot.text("text") ?: return null
            val author = snapshot.text("createdByUser") ?: return null
            val isMine = author == currentUserId
            return ChatObject(text, isMine, if (isMine) myImageUrl else matchImageUrl)
        }
    }
}
