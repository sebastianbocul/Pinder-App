package com.pinder.app.persistance;

import com.google.firebase.database.DataSnapshot;
import com.pinder.app.models.ChatObject;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FirebaseChatRepositoryTest {
    @Test
    void myMessage_usesMyPicture() {
        ChatObject message = convert("Hi", "me");

        assertEquals("Hi", message.getMessage());
        assertTrue(message.getCurrentUser());
        assertEquals("myImage", message.getProfileImageUrl());
    }

    @Test
    void messageFromMatch_usesTheirPicture() {
        ChatObject message = convert("Hello", "match");

        assertFalse(message.getCurrentUser());
        assertEquals("matchImage", message.getProfileImageUrl());
    }

    @Test
    void incompleteMessage_isSkipped() {
        assertNull(convert(null, "me"));
        assertNull(convert("Hi", null));
    }

    private static ChatObject convert(String text, String author) {
        DataSnapshot textSnapshot = mock(DataSnapshot.class);
        when(textSnapshot.getValue()).thenReturn(text);
        DataSnapshot authorSnapshot = mock(DataSnapshot.class);
        when(authorSnapshot.getValue()).thenReturn(author);
        DataSnapshot message = mock(DataSnapshot.class);
        when(message.child("text")).thenReturn(textSnapshot);
        when(message.child("createdByUser")).thenReturn(authorSnapshot);
        return FirebaseChatRepository.toChatObject(message, "me", "matchImage", "myImage");
    }
}
