package com.pinder.app.persistance

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseReference
import com.pinder.app.models.MatchesObject
import com.pinder.app.repository.MatchesRepository
import com.pinder.app.util.SharedPreferencesHelper
import com.pinder.app.util.ChildListener
import com.pinder.app.util.readOnce
import com.pinder.app.util.text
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
    private val _matches = MutableStateFlow<List<MatchesObject>?>(null)

    override val matches: StateFlow<List<MatchesObject>?> get() = _matches

    init {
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
        val chat = database.child("Chat").child(chatId)
        chat.limitToLast(1).addChildEventListener(object : ChildListener() {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val text = snapshot.text("text") ?: return
                val author = snapshot.text("createdByUser") ?: return
                loadMatch(matchId, mutualTags, text, createdByMe = author == currentUserId, sortId = snapshot.key!!)
            }
        })
        chat.readOnce {
            if (!it.exists()) loadMatch(matchId, mutualTags, null, createdByMe = false, sortId = chatId)
        }
    }

    private fun loadMatch(matchId: String, mutualTags: List<String>, message: String?, createdByMe: Boolean, sortId: String) {
        database.child("Users").child(matchId).readOnce(onRefused = { publish() }) { user ->
            if (user.exists()) {
                loaded.removeAll { it.userId == matchId }
                loaded += MatchesObject(matchId, user.text("name").orEmpty(), user.text("profileImageUrl").orEmpty(),
                        message, createdByMe, sortId, mutualTags)
            }
            publish()
        }
    }

    private fun publish() {
        _matches.value = loaded.toList()
    }
}
