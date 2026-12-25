package com.pinder.app.matches

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import com.pinder.app.chat.LAST_READ
import com.pinder.app.common.ChildListener
import com.pinder.app.common.SharedPreferencesHelper
import com.pinder.app.common.readOnce
import com.pinder.app.common.text
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FirebaseMatchesRepository(
        private val context: Context,
        auth: FirebaseAuth,
        private val database: DatabaseReference) : MatchesRepository {
    private val currentUserId = auth.currentUser!!.uid
    private val currentUserReference = database.child("Users").child(currentUserId)
    private val matchesReference = currentUserReference.child("connections").child("matches")
    private val loaded = ArrayList<MatchesObject>()

    /** For the id of each chat the last message I have seen in it. Null until it is known. */
    private var lastRead: Map<String, String>? = null
    private val chatIds = HashMap<String, String>()
    private var isWaitingForLastRead = false
    private val _matches = MutableStateFlow<List<MatchesObject>?>(null)

    override val matches: StateFlow<List<MatchesObject>?> get() = _matches

    init {
        followLastRead()
        loadMatches()
        followMyPicture()
    }

    /** Keeps my picture on the phone, where the chat takes it from. */
    private fun followMyPicture() {
        SharedPreferencesHelper.setCurrentProfilePicture(context, "default")
        currentUserReference.addChildEventListener(object : ChildListener() {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) = save(snapshot)

            override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) = save(snapshot)

            private fun save(field: DataSnapshot) {
                if (field.key != "profileImageUrl") return
                SharedPreferencesHelper.setCurrentProfilePicture(context, field.value?.toString() ?: return)
            }
        })
    }

    /** Read messages are saved by the chat, so another phone of mine knows about them too. */
    private fun followLastRead() {
        database.child(LAST_READ).child(currentUserId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) = save(snapshot.children.associate { it.key!! to it.value.toString() })

            override fun onCancelled(error: DatabaseError) = save(emptyMap())

            private fun save(read: Map<String, String>) {
                lastRead = read
                if (isWaitingForLastRead || _matches.value != null) publish()
            }
        })
    }

    private fun loadMatches() {
        matchesReference.addChildEventListener(object : ChildListener() {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val mutualTags = snapshot.child("mutualTags").children.mapNotNull { it.key }
                followLastMessage(snapshot.key!!, snapshot.text("ChatId") ?: return, mutualTags)
            }

            override fun onChildRemoved(snapshot: DataSnapshot) {
                loaded.removeAll { it.userId == snapshot.key }
                publish()
            }
        })
        // The listener above says nothing when there are no matches
        matchesReference.readOnce { if (!it.exists()) publish() }
    }

    private fun followLastMessage(matchId: String, chatId: String, mutualTags: List<String>) {
        chatIds[matchId] = chatId
        val chat = database.child("Chat").child(chatId)
        chat.limitToLast(1).addChildEventListener(object : ChildListener() {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val text = snapshot.text("text") ?: return
                val author = snapshot.text("createdByUser") ?: return
                loadMatch(matchId, mutualTags, text, createdByMe = author == currentUserId, sortId = snapshot.key!!)
            }
        })
        chat.limitToLast(1).readOnce {
            if (!it.exists()) loadMatch(matchId, mutualTags, null, createdByMe = false, sortId = chatId)
        }
    }

    private fun loadMatch(matchId: String, mutualTags: List<String>, message: String?, createdByMe: Boolean, sortId: String) {
        database.child("Users").child(matchId).readOnce(onRefused = { publish() }) { user ->
            if (user.exists()) {
                loaded.removeAll { it.userId == matchId }
                loaded += MatchesObject(matchId, user.text("name").orEmpty(), user.text("profileImageUrl").orEmpty(),
                        message, createdByMe, isUnread = false, sortId, mutualTags)
            }
            publish()
        }
    }

    private fun publish() {
        val read = lastRead
        isWaitingForLastRead = read == null
        // Otherwise everything would look unread for a moment
        if (read != null) _matches.value = loaded.map { it.copy(isUnread = isUnread(it, read[chatIds[it.userId]])) }
    }

    /** Ids of messages grow with time. */
    private fun isUnread(match: MatchesObject, lastRead: String?) =
            match.lastMessage != null && !match.isCreatedByMe && (lastRead == null || match.sortId > lastRead)
}
