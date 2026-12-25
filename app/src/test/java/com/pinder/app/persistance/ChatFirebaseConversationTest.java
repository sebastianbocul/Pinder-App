package com.pinder.app.persistance;

import androidx.lifecycle.LiveData;

import com.pinder.app.FakeFirebase;
import com.pinder.app.InstantExecutorExtension;
import com.pinder.app.models.ChatObject;
import com.pinder.app.util.Resource;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(InstantExecutorExtension.class)
class ChatFirebaseConversationTest {
    private final FakeFirebase firebase = new FakeFirebase("me");
    private final ChatFirebase chat = new ChatFirebase();

    @BeforeEach
    void setup() {
        firebase.set("Users/me/connections/matches/adam/ChatId", "chat1");
        firebase.set("Chat/chat1/m1", message("adam", "Hello"));
    }

    @AfterEach
    void tearDown() {
        firebase.close();
    }

    @Test
    void messages_areLoadedAndFollowed() {
        LiveData<Resource<List<ChatObject>>> messages = open();
        firebase.set("Chat/chat1/m2", message("me", "Hi"));

        assertEquals(Resource.Status.SUCCESS, messages.getValue().status);
        assertEquals(Arrays.asList("Hello", "Hi"), texts(messages));
    }

    @Test
    void newChat_isReadyWithoutMessages() {
        firebase.set("Chat/chat1", null);
        LiveData<Resource<List<ChatObject>>> messages = open();

        assertEquals(Resource.Status.SUCCESS, messages.getValue().status);
        assertEquals(Collections.emptyList(), texts(messages));
    }

    @Test
    void sentMessage_isSavedWithItsAuthor_andShown() {
        LiveData<Resource<List<ChatObject>>> messages = open();
        chat.sendMessage("How are you?");

        assertEquals(message("me", "How are you?"), firebase.get("Chat/chat1/pushed1"));
        assertEquals(Arrays.asList("Hello", "How are you?"), texts(messages));
    }

    @Test
    void someoneWhoIsNotAMatch_hasNoChat() {
        LiveData<Resource<List<ChatObject>>> messages = chat.getMessages("ewa", "theirs", "mine");
        assertEquals(Resource.Status.EMPTY, messages.getValue().status);
    }

    @Test
    void newMatchUnknownToThePhone_hasAChat() {
        firebase.rememberOnPhone("Users/me/connections/matches/adam/ChatId", null);

        LiveData<Resource<List<ChatObject>>> messages = open();
        assertEquals(Resource.Status.SUCCESS, messages.getValue().status);
        assertEquals(Collections.singletonList("Hello"), texts(messages));
    }

    @Test
    void unmatching_closesTheOpenChat() {
        LiveData<Resource<List<ChatObject>>> messages = open();
        firebase.set("Chat/chat1", null);
        assertEquals(Resource.Status.EMPTY, messages.getValue().status);
    }

    @Test
    void chatThatMayNotBeRead_countsAsNoMatch() {
        firebase.denyReading("Chat/chat1");
        assertEquals(Resource.Status.EMPTY, open().getValue().status);
    }

    @Test
    void whenTheMatchCannotBeRead_thereIsAnError() {
        firebase.denyReading("Users/me");
        LiveData<Resource<List<ChatObject>>> messages = open();

        assertEquals(Resource.Status.ERROR, messages.getValue().status);
        assertEquals("Permission denied", messages.getValue().message);
    }

    @Test
    void closedChat_noLongerListens() {
        LiveData<Resource<List<ChatObject>>> messages = open();
        chat.stop();
        firebase.set("Chat/chat1/m2", message("me", "Hi"));

        assertEquals(0, firebase.getActiveListeners());
        assertEquals(Collections.singletonList("Hello"), texts(messages));
    }

    private LiveData<Resource<List<ChatObject>>> open() {
        return chat.getMessages("adam", "theirs", "mine");
    }

    private static List<String> texts(LiveData<Resource<List<ChatObject>>> messages) {
        return messages.getValue().data.stream().map(ChatObject::getMessage).collect(Collectors.toList());
    }

    private static Map<String, Object> message(String author, String text) {
        Map<String, Object> message = new HashMap<>();
        message.put("createdByUser", author);
        message.put("text", text);
        return message;
    }
}
