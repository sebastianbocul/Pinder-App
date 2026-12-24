package com.pinder.app.persistance;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MainFirebaseTest {
    @Test
    void match_isSavedForBothUsersTogetherWithChatMembers() {
        Map<String, Object> updates = MainFirebase.matchUpdates("me", "adam", "chat1", Collections.singletonMap("bike", true));

        assertEquals(new HashSet<>(Arrays.asList("ChatMembers/chat1",
                "Users/me/connections/matches/adam", "Users/adam/connections/matches/me")), updates.keySet());
        assertEquals(new HashSet<>(Arrays.asList("me", "adam")), ((Map<?, ?>) updates.get("ChatMembers/chat1")).keySet());
        Map<?, ?> match = (Map<?, ?>) updates.get("Users/me/connections/matches/adam");
        assertEquals("chat1", match.get("ChatId"));
        assertEquals(Collections.singletonMap("bike", true), match.get("mutualTags"));
    }
}
