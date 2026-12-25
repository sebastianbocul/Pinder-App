package com.pinder.app.persistance;

import com.google.android.gms.maps.model.LatLng;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FirebaseMainRepositoryTest {
    @Test
    void match_isSavedForBothUsersTogetherWithChatMembers() {
        Map<String, Object> updates = FirebaseMainRepository.matchUpdates("me", "adam", "chat1", Collections.singletonMap("bike", true));

        assertEquals(new HashSet<>(Arrays.asList("ChatMembers/chat1",
                "Users/me/connections/matches/adam", "Users/adam/connections/matches/me")), updates.keySet());
        assertEquals(new HashSet<>(Arrays.asList("me", "adam")), ((Map<?, ?>) updates.get("ChatMembers/chat1")).keySet());
        Map<?, ?> match = (Map<?, ?>) updates.get("Users/me/connections/matches/adam");
        assertEquals("chat1", match.get("ChatId"));
        assertEquals(Collections.singletonMap("bike", true), match.get("mutualTags"));
    }

    @Test
    void savedLocation_hasNoStreetAddress() {
        Map<String, Object> updates = FirebaseMainRepository.locationUpdates(new LatLng(52.23, 21.01), null);

        assertEquals(52.23, updates.get("latitude"));
        assertEquals("Not found", updates.get("locality"));
        assertTrue(updates.containsKey("address"));
        assertNull(updates.get("address"));
    }
}
