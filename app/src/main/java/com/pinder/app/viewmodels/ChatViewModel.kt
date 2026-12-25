package com.pinder.app.viewmodels

import androidx.lifecycle.ViewModel
import com.pinder.app.models.ChatObject
import com.pinder.app.repository.ChatRepository
import com.pinder.app.util.Resource
import kotlinx.coroutines.flow.StateFlow

class ChatViewModel(private val chatRepository: ChatRepository) : ViewModel() {
    enum class SendResult { SENT, BLANK, NOT_READY, NOT_A_MATCH }

    private var messages: StateFlow<Resource<List<ChatObject>>?>? = null

    private val status get() = messages?.value?.status ?: Resource.Status.LOADING

    /** Whether the conversation has been looked up, so that a message can be sent or rejected. */
    val isReady get() = status == Resource.Status.SUCCESS || status == Resource.Status.EMPTY

    /** Loads the conversation once; later calls, e.g. after a rotation, return the same messages. */
    fun getMessages(matchId: String, matchImageUrl: String?, myImageUrl: String?): StateFlow<Resource<List<ChatObject>>?> =
            messages ?: chatRepository.getMessages(matchId, matchImageUrl, myImageUrl).also { messages = it }

    fun sendMessage(text: String): SendResult {
        val message = text.trim()
        return when {
            !isReady -> SendResult.NOT_READY
            message.isEmpty() -> SendResult.BLANK
            status == Resource.Status.EMPTY -> SendResult.NOT_A_MATCH
            else -> {
                chatRepository.sendMessage(message)
                SendResult.SENT
            }
        }
    }
}
