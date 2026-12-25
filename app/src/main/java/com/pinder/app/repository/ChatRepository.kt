package com.pinder.app.repository

import androidx.lifecycle.LiveData
import com.pinder.app.models.ChatObject
import com.pinder.app.persistance.ChatFirebase
import com.pinder.app.util.Resource

class ChatRepository(private val chatFirebase: ChatFirebase) {
    fun getMessages(matchId: String, matchImageUrl: String?, myImageUrl: String?): LiveData<Resource<List<ChatObject>>> =
            chatFirebase.getMessages(matchId, matchImageUrl, myImageUrl)

    fun sendMessage(text: String) = chatFirebase.sendMessage(text)
}
