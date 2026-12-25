package com.pinder.app.chat

import com.pinder.app.MainDispatcherExtension
import com.pinder.app.MainDispatcherExtension.Companion.show
import com.pinder.app.anything
import com.pinder.app.chat.ChatViewModel.SendResult
import com.pinder.app.common.Resource
import com.pinder.app.main.Route
import com.pinder.app.settings.PhoneSettings
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when` as whenever

@ExtendWith(MainDispatcherExtension::class)
class ChatViewModelTest {
    private val messages = MutableStateFlow<Resource<List<ChatObject>>?>(null)
    private lateinit var repository: ChatRepository
    private lateinit var viewModel: ChatViewModel

    @BeforeEach
    fun setup() {
        repository = mock(ChatRepository::class.java)
        whenever(repository.getMessages("match", "matchImage", "myImage")).thenReturn(messages)
        val phone = mock(PhoneSettings::class.java)
        whenever(phone.myPicture).thenReturn("myImage")
        viewModel = ChatViewModel(Route.Chat("match", "Adam", "matchImage"), repository, phone)
        show(viewModel.uiState)
    }

    @Test
    fun sendMessage_beforeTheChatIsOpened_isNotSent() {
        assertEquals(SendResult.NOT_READY, viewModel.sendMessage("Hi"))
        verify(repository, never()).sendMessage(anything())
    }

    @Test
    fun sendMessage_whileTheChatIsLoading_isNotSent() {
        open(Resource.loading(ArrayList()))

        assertEquals(SendResult.NOT_READY, viewModel.sendMessage("Hi"))
        verify(repository, never()).sendMessage(anything())
    }

    @Test
    fun sendMessage_afterALoadingError_isNotSent() {
        open(Resource.error("Permission denied", ArrayList()))

        assertEquals(SendResult.NOT_READY, viewModel.sendMessage("Hi"))
        verify(repository, never()).sendMessage(anything())
    }

    @Test
    fun sendMessage_onceTheChatIsLoaded_sendsTrimmedText() {
        open(Resource.success(ArrayList()))

        assertEquals(SendResult.SENT, viewModel.sendMessage("  Hi there \n"))
        verify(repository).sendMessage("Hi there")
    }

    @Test
    fun sendMessage_blankText_isNotSent() {
        open(Resource.success(ArrayList()))

        assertEquals(SendResult.BLANK, viewModel.sendMessage("   "))
        verify(repository, never()).sendMessage(anything())
    }

    @Test
    fun sendMessage_whenNoLongerAMatch_isRejected() {
        open(Resource.success(ArrayList()))
        messages.value = Resource.emptydata(ArrayList())

        assertEquals(SendResult.NOT_A_MATCH, viewModel.sendMessage("Hi"))
        verify(repository, never()).sendMessage(anything())
    }

    @Test
    fun messages_areShown_alsoWhenTheRepositoryAddsThemToTheSameList() {
        assertEquals(ChatUiState(Resource.Status.LOADING, emptyList()), viewModel.uiState.value)
        val hi = ChatObject("Hi", false, null, "1")
        val hello = ChatObject("Hello", true, null, "2")
        val list = arrayListOf(hi)
        open(Resource.success(list))
        assertEquals(ChatUiState(Resource.Status.SUCCESS, listOf(hi)), viewModel.uiState.value)
        list += hello
        open(Resource.success(list))
        assertEquals(listOf(hi, hello), viewModel.uiState.value.messages)
    }

    @Test
    fun olderMessages_areAskedFor() {
        viewModel.loadOlder()
        verify(repository).loadOlder()
    }

    private fun open(resource: Resource<List<ChatObject>>) {
        messages.value = resource
    }
}
