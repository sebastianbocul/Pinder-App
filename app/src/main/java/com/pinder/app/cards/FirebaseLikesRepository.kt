package com.pinder.app.cards

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.pinder.app.common.Event
import com.pinder.app.common.readOnce
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FirebaseLikesRepository(private val auth: FirebaseAuth, private val database: DatabaseReference) : LikesRepository {
    private val _newMatch = MutableStateFlow<Event<Card>?>(null)
    private val users get() = database.child("Users")
    private val currentUserId get() = auth.currentUser!!.uid

    override val newMatch: StateFlow<Event<Card>?> get() = _newMatch

    override fun like(card: Card) {
        val myId = currentUserId
        users.child(card.userId).child("connections").child("yes").child(myId).setValue(true)
        users.child(myId).child("connections").child("yes").child(card.userId).readOnce { likesMe ->
            if (!likesMe.exists()) return@readOnce
            val chatId = database.child("Chat").push().key!!
            database.updateChildren(matchUpdates(myId, card.userId, chatId, card.mutualTagsMap)) { error, _ ->
                if (error != null) Log.e(TAG, "like: $error")
            }
            _newMatch.value = Event(card)
        }
    }

    override fun dislike(card: Card) {
        myDislike(card).setValue(true)
    }

    override fun undoDislike(card: Card) {
        myDislike(card).removeValue()
    }

    private fun myDislike(card: Card) = users.child(card.userId).child("connections").child("nope").child(currentUserId)

    companion object {
        private const val TAG = "LikesRepository"

        /** ChatMembers lets the database rules open the chat only to these two users. */
        @JvmStatic
        fun matchUpdates(currentUserId: String, userId: String, chatId: String, mutualTags: Map<String, Boolean>): Map<String, Any?> {
            val match = mapOf("ChatId" to chatId, "mutualTags" to mutualTags)
            return mapOf(
                    "ChatMembers/$chatId" to mapOf(currentUserId to true, userId to true),
                    "Users/$currentUserId/connections/matches/$userId" to match,
                    "Users/$userId/connections/matches/$currentUserId" to match)
        }
    }
}
