package com.pinder.app.persistance

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.FirebaseDatabase
import com.pinder.app.models.MatchesObject
import com.pinder.app.ui.dialogs.SharedPreferencesHelper
import com.pinder.app.util.ChildListener
import com.pinder.app.util.Resource
import com.pinder.app.util.readOnce
import com.pinder.app.util.text

class MatchesFirebase(private val context: Context) {
    private val currentUserId = FirebaseAuth.getInstance().currentUser!!.uid
    private val database = FirebaseDatabase.getInstance().reference
    private val currentUserReference = database.child("Users").child(currentUserId)
    private val matchesReference = currentUserReference.child("connections").child("matches")
    private val myTags = HashSet<String>()
    private val matches = ArrayList<MatchesObject>()
    private val tagsLD = MutableLiveData<Resource<ArrayList<String>>>()
    private val matchesLD = MutableLiveData<Resource<ArrayList<MatchesObject>>>()

    /** Tags I have in common with any of my matches. */
    val tags: LiveData<Resource<ArrayList<String>>> get() = tagsLD
    val oryginalMatches: LiveData<Resource<ArrayList<MatchesObject>>> get() = matchesLD

    init {
        loadMatches()
        loadTags()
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

    private fun loadTags() {
        myTags.clear()
        matchesReference.readOnce { matches ->
            if (!matches.exists()) publishTags()
            for (match in matches.children) {
                matchesReference.child(match.key!!).child("mutualTags").readOnce { tags ->
                    tags.children.mapNotNullTo(myTags) { it.key }
                    publishTags()
                }
            }
        }
    }

    private fun publishTags() = tagsLD.postValue(Resource.success(ArrayList(myTags)))

    private fun loadMatches() {
        matchesReference.addChildEventListener(object : ChildListener() {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                followLastMessage(snapshot.key!!, snapshot.text("ChatId") ?: return)
                loadTags()
            }

            override fun onChildRemoved(snapshot: DataSnapshot) {
                if (matches.removeAll { it.userId == snapshot.key }) publishMatches()
                loadTags()
            }
        })
    }

    private fun followLastMessage(matchId: String, chatId: String) {
        val chat = database.child("Chat").child(chatId)
        chat.addChildEventListener(object : ChildListener() {
            override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
                val text = snapshot.text("text") ?: return
                val author = snapshot.text("createdByUser") ?: return
                loadMatch(matchId, text, createdByMe = author == currentUserId, sortId = snapshot.key!!)
            }
        })
        chat.readOnce {
            if (!it.exists()) loadMatch(matchId, "No messages...", createdByMe = false, sortId = chatId)
        }
    }

    private fun loadMatch(matchId: String, message: String, createdByMe: Boolean, sortId: String) {
        database.child("Users").child(matchId).readOnce { user ->
            if (!user.exists()) return@readOnce
            val shortMessage = if (message.length < MAX_MESSAGE_LENGTH) message else message.take(MAX_MESSAGE_LENGTH) + "..."
            val known = matches.find { it.userId == matchId }
            if (known != null) {
                known.lastMessage = shortMessage
                known.sortId = sortId
                known.isCreatedByMe = createdByMe
            } else {
                val mutualTags = user.child("connections").child("matches").child(currentUserId).child("mutualTags")
                matches += MatchesObject(matchId, user.text("name").orEmpty(), user.text("profileImageUrl").orEmpty(),
                        shortMessage, createdByMe, sortId, mutualTags.children.mapNotNull { it.key })
            }
            publishMatches()
        }
    }

    private fun publishMatches() = matchesLD.postValue(Resource.success(matches))

    private companion object {
        const val MAX_MESSAGE_LENGTH = 20
    }
}
