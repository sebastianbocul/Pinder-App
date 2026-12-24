package com.pinder.app.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.pinder.app.models.ChatObject;
import com.pinder.app.repository.ChatRepository;
import com.pinder.app.util.Resource;

import java.util.List;

public class ChatViewModel extends ViewModel {
    public enum SendResult {SENT, BLANK, NOT_READY, NOT_A_MATCH}

    private final ChatRepository chatRepository;
    private LiveData<Resource<List<ChatObject>>> messages;

    public ChatViewModel(ChatRepository chatRepository) {
        this.chatRepository = chatRepository;
    }

    /**
     * Loads the conversation once; later calls, e.g. after a rotation, return the same messages.
     */
    public LiveData<Resource<List<ChatObject>>> getMessages(String matchId, String matchImageUrl, String myImageUrl) {
        if (messages == null) {
            messages = chatRepository.getMessages(matchId, matchImageUrl, myImageUrl);
        }
        return messages;
    }

    /**
     * Whether the conversation has been looked up, so that a message can be sent or rejected.
     */
    public boolean isReady() {
        Resource.Status status = getStatus();
        return status == Resource.Status.SUCCESS || status == Resource.Status.EMPTY;
    }

    public SendResult sendMessage(String text) {
        if (!isReady()) {
            return SendResult.NOT_READY;
        }
        String message = text.trim();
        if (message.isEmpty()) {
            return SendResult.BLANK;
        }
        if (getStatus() == Resource.Status.EMPTY) {
            return SendResult.NOT_A_MATCH;
        }
        chatRepository.sendMessage(message);
        return SendResult.SENT;
    }

    private Resource.Status getStatus() {
        Resource<List<ChatObject>> resource = messages == null ? null : messages.getValue();
        return resource == null ? Resource.Status.LOADING : resource.status;
    }
}
