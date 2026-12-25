package com.pinder.app.chat

import com.pinder.app.common.Resource
import kotlinx.coroutines.flow.StateFlow

interface ChatRepository {
    /**
     * LOADING until the conversation is found, then SUCCESS with the newest messages and every next one.
     * EMPTY means the users are not (or no longer) a match.
     */
    fun getMessages(matchId: String, matchImageUrl: String?, myImageUrl: String?): StateFlow<Resource<List<ChatObject>>?>

    /** Adds a part of the older messages, if there are any. */
    fun loadOlder()

    fun sendMessage(text: String)

    /** Remembers that I have seen all messages loaded so far. */
    fun markAsRead()
}
