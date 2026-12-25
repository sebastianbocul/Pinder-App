package com.pinder.app.persistance;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FirebaseSettingsRepositoryTest {
    @Test
    void deletingAccount_removesEverythingAboutTheUser() {
        Map<String, Object> updates = FirebaseSettingsRepository.accountDeletionUpdates("me",
                Arrays.asList("default", "bike"), Collections.singletonMap("adam", "chat1"));

        assertEquals(new HashSet<>(Arrays.asList(
                "Users/me", "Geofire/me", "Tokens/me", "Tags/default/me", "Tags/bike/me",
                "Users/adam/connections/matches/me", "Users/adam/connections/yes/me", "Chat/chat1", "ChatMembers/chat1")), updates.keySet());
        assertEquals(Collections.singleton(null), new HashSet<>(updates.values()));
    }

    @Test
    void deletingAccount_withBrokenMatch_neverTouchesAllChats() {
        Map<String, String> chatIds = new HashMap<>();
        chatIds.put("adam", null);

        assertTrue(FirebaseSettingsRepository.accountDeletionUpdates("me", Collections.emptyList(), chatIds).keySet().stream()
                .noneMatch(path -> path.startsWith("Chat")));
    }

    @Test
    void signIn_isRecentForFourMinutes() {
        assertTrue(FirebaseSettingsRepository.isSignInRecent(1000, 1000));
        assertTrue(FirebaseSettingsRepository.isSignInRecent(1000, 1239));
        assertFalse(FirebaseSettingsRepository.isSignInRecent(1000, 1240));
    }
}
