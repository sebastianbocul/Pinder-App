package com.pinder.app.viewmodels;

import com.pinder.app.MainDispatcherExtension;
import com.pinder.app.models.ChatObject;
import com.pinder.app.repository.ChatRepository;
import com.pinder.app.util.Resource;
import com.pinder.app.viewmodels.ChatViewModel.SendResult;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.List;

import kotlinx.coroutines.flow.MutableStateFlow;

import static kotlinx.coroutines.flow.StateFlowKt.MutableStateFlow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MainDispatcherExtension.class)
class ChatViewModelTest {
    private final MutableStateFlow<Resource<List<ChatObject>>> messages = MutableStateFlow(null);
    private ChatRepository repository;
    private ChatViewModel viewModel;

    @BeforeEach
    void setup() {
        repository = mock(ChatRepository.class);
        when(repository.getMessages("match", "matchImage", "myImage")).thenReturn(messages);
        viewModel = new ChatViewModel(repository);
    }

    @Test
    void sendMessage_beforeTheChatIsOpened_isNotSent() {
        assertEquals(SendResult.NOT_READY, viewModel.sendMessage("Hi"));
        verify(repository, never()).sendMessage(any());
    }

    @Test
    void sendMessage_whileTheChatIsLoading_isNotSent() {
        open(Resource.loading(new ArrayList<>()));

        assertFalse(viewModel.isReady());
        assertEquals(SendResult.NOT_READY, viewModel.sendMessage("Hi"));
        verify(repository, never()).sendMessage(any());
    }

    @Test
    void sendMessage_afterALoadingError_isNotSent() {
        open(Resource.error("Permission denied", new ArrayList<>()));

        assertFalse(viewModel.isReady());
        assertEquals(SendResult.NOT_READY, viewModel.sendMessage("Hi"));
        verify(repository, never()).sendMessage(any());
    }

    @Test
    void sendMessage_onceTheChatIsLoaded_sendsTrimmedText() {
        open(Resource.success(new ArrayList<>()));

        assertTrue(viewModel.isReady());
        assertEquals(SendResult.SENT, viewModel.sendMessage("  Hi there \n"));
        verify(repository).sendMessage("Hi there");
    }

    @Test
    void sendMessage_blankText_isNotSent() {
        open(Resource.success(new ArrayList<>()));

        assertEquals(SendResult.BLANK, viewModel.sendMessage("   "));
        verify(repository, never()).sendMessage(any());
    }

    @Test
    void sendMessage_whenNoLongerAMatch_isRejected() {
        open(Resource.success(new ArrayList<>()));
        messages.setValue(Resource.emptydata(new ArrayList<>()));

        assertTrue(viewModel.isReady());
        assertEquals(SendResult.NOT_A_MATCH, viewModel.sendMessage("Hi"));
        verify(repository, never()).sendMessage(any());
    }

    @Test
    void getMessages_calledAgain_doesNotReloadTheChat() {
        assertSame(viewModel.getMessages("match", "matchImage", "myImage"),
                viewModel.getMessages("match", "matchImage", "myImage"));
        verify(repository, times(1)).getMessages("match", "matchImage", "myImage");
    }

    private void open(Resource<List<ChatObject>> resource) {
        viewModel.getMessages("match", "matchImage", "myImage");
        messages.setValue(resource);
    }
}
