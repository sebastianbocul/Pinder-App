package com.pinder.app.repository;

import androidx.lifecycle.LiveData;

import com.pinder.app.models.ChatObject;
import com.pinder.app.persistance.ChatFirebase;
import com.pinder.app.util.Resource;

import java.util.List;

public class ChatRepository {
    private final ChatFirebase chatFirebase;

    public ChatRepository(ChatFirebase chatFirebase) {
        this.chatFirebase = chatFirebase;
    }

    public LiveData<Resource<List<ChatObject>>> getMessages(String matchId, String matchImageUrl, String myImageUrl) {
        return chatFirebase.getMessages(matchId, matchImageUrl, myImageUrl);
    }

    public void sendMessage(String text) {
        chatFirebase.sendMessage(text);
    }
}
