package com.pinder.app.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pinder.app.common.Resource
import com.pinder.app.common.Resource.Status
import com.pinder.app.common.whileShown
import com.pinder.app.main.Route
import com.pinder.app.settings.PhoneSettings
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * @param status LOADING until the conversation is found, EMPTY when we are not a match
 * @param messages from the oldest; the oldest ones may not be loaded yet
 */
data class ChatUiState(val status: Status = Status.LOADING, val messages: List<ChatObject> = emptyList())

@HiltViewModel(assistedFactory = ChatViewModel.Factory::class)
class ChatViewModel @AssistedInject constructor(
        @Assisted route: Route.Chat,
        private val chatRepository: ChatRepository,
        phoneSettings: PhoneSettings) : ViewModel() {
    enum class SendResult { SENT, BLANK, NOT_READY, NOT_A_MATCH }

    private val conversation: StateFlow<Resource<List<ChatObject>>?> =
            chatRepository.getMessages(route.matchId, route.imageUrl, phoneSettings.myPicture)
    private val status get() = conversation.value?.status ?: Status.LOADING

    /** The repository adds messages to the same list, in which Compose does not see changes, so the screen gets copies. */
    val uiState: StateFlow<ChatUiState> = conversation.map { it?.run { ChatUiState(status, data.orEmpty().toList()) } ?: ChatUiState() }
            .stateIn(viewModelScope, whileShown, ChatUiState())

    fun sendMessage(text: String): SendResult {
        val message = text.trim()
        return when {
            status != Status.SUCCESS && status != Status.EMPTY -> SendResult.NOT_READY
            message.isEmpty() -> SendResult.BLANK
            status == Status.EMPTY -> SendResult.NOT_A_MATCH
            else -> {
                chatRepository.sendMessage(message)
                SendResult.SENT
            }
        }
    }

    fun markAsRead() = chatRepository.markAsRead()

    fun loadOlder() = chatRepository.loadOlder()

    @AssistedFactory
    interface Factory {
        fun create(route: Route.Chat): ChatViewModel
    }
}
