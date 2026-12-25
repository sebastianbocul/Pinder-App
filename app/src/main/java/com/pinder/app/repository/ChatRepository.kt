package com.pinder.app.repository

import com.pinder.app.models.ChatObject
import com.pinder.app.persistance.ChatFirebase
import com.pinder.app.util.Resource
import kotlinx.coroutines.flow.StateFlow

class ChatRepository(private val chatFirebase: ChatFirebase) {
    fun getMessages(matchId: String, matchImageUrl: String?, myImageUrl: String?): StateFlow<Resource<List<ChatObject>>?> =
            chatFirebase.getMessages(matchId, matchImageUrl, myImageUrl)

    fun sendMessage(text: String) = chatFirebase.sendMessage(text)
}
