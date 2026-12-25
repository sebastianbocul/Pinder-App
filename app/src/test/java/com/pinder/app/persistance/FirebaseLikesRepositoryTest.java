package com.pinder.app.persistance;

import com.pinder.app.FakeFirebase;
import com.pinder.app.models.Card;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class FirebaseLikesRepositoryTest {
    private final FakeFirebase firebase = new FakeFirebase("me");
    private final FirebaseLikesRepository likes = new FirebaseLikesRepository(firebase.auth, firebase.database);
    private final Card adam = new Card("adam", "Adam", "default", Collections.emptyList(), "Male", "01/01/1995", "#date ",
            Collections.singletonMap("date", true), 1, "", true, "");

    @AfterEach
    void tearDown() {
        firebase.close();
    }

    @Test
    void like_isSavedAtTheOtherPerson() {
        likes.like(adam);

        assertEquals(true, firebase.get("Users/adam/connections/yes/me"));
        assertNull(likes.getNewMatch().getValue());
        assertNull(firebase.get("ChatMembers"));
    }

    @Test
    void mutualLike_isAMatchForBoth() {
        firebase.set("Users/me/connections/yes/adam", true);
        likes.like(adam);

        assertSame(adam, likes.getNewMatch().getValue().getContentIfNotHandled());
        Object chatId = firebase.get("Users/me/connections/matches/adam/ChatId");
        assertEquals(chatId, firebase.get("Users/adam/connections/matches/me/ChatId"));
        assertEquals(true, firebase.get("Users/adam/connections/matches/me/mutualTags/date"));
        assertEquals(new HashSet<>(Arrays.asList("me", "adam")), ((Map<?, ?>) firebase.get("ChatMembers/" + chatId)).keySet());
    }

    @Test
    void likeThatCannotBeChecked_isNoMatch() {
        firebase.denyReading("Users/me/connections/yes/adam");
        likes.like(adam);

        assertEquals(true, firebase.get("Users/adam/connections/yes/me"));
        assertNull(likes.getNewMatch().getValue());
    }

    @Test
    void dislike_isSavedAtTheOtherPerson() {
        likes.dislike(adam);
        assertEquals(true, firebase.get("Users/adam/connections/nope/me"));
    }

    @Test
    void match_isSavedForBothUsersTogetherWithChatMembers() {
        Map<String, Object> updates = FirebaseLikesRepository.matchUpdates("me", "adam", "chat1", Collections.singletonMap("bike", true));

        assertEquals(new HashSet<>(Arrays.asList("ChatMembers/chat1",
                "Users/me/connections/matches/adam", "Users/adam/connections/matches/me")), updates.keySet());
        Map<?, ?> match = (Map<?, ?>) updates.get("Users/me/connections/matches/adam");
        assertEquals("chat1", match.get("ChatId"));
        assertEquals(Collections.singletonMap("bike", true), match.get("mutualTags"));
    }
}
