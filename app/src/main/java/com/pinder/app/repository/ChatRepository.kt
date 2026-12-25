package com.pinder.app.repository

import com.pinder.app.models.ChatObject
import com.pinder.app.util.Resource
import kotlinx.coroutines.flow.StateFlow

interface ChatRepository {
    /**
     * LOADING until the conversation is found, then SUCCESS with every message so far.
     * EMPTY means the users are not (or no longer) a match.
     */
    fun getMessages(matchId: String, matchImageUrl: String?, myImageUrl: String?): StateFlow<Resource<List<ChatObject>>?>

    fun sendMessage(text: String)
}
