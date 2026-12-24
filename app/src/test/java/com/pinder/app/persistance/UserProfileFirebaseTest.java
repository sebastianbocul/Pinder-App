package com.pinder.app.persistance;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.pinder.app.InstantExecutorExtension;
import com.pinder.app.models.UserProfile;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(InstantExecutorExtension.class)
class UserProfileFirebaseTest {
    private final Map<String, Object> database = new HashMap<>();
    private final Set<String> readPaths = new HashSet<>();
    private final UserProfileFirebase firebase = new UserProfileFirebase(database(), "me");

    @Test
    void profile_isBuiltFromItsFields() {
        database.put("Users/adam/name", "Adam");
        database.put("Users/adam/location/latitude", 52);
        database.put("Users/adam/location/longitude", 21.0);
        database.put("Users/me/location/latitude", 53.0);
        database.put("Users/me/location/longitude", 21.0);

        UserProfile profile = firebase.getProfile("adam").getValue();
        assertEquals("Adam", profile.getName());
        assertEquals("", profile.getDescription());
        assertEquals(111, profile.getDistance(), 1);
    }

    @Test
    void profileWithoutLocation_hasNoDistance() {
        database.put("Users/adam/name", "Adam");

        assertNull(firebase.getProfile("adam").getValue().getDistance());
    }

    @Test
    void ownProfile_isLoaded() {
        database.put("Users/me/name", "Ania");

        assertEquals("Ania", firebase.getProfile("me").getValue().getName());
    }

    @Test
    void wholeUsers_areNeverRead() {
        firebase.getProfile("adam");
        firebase.isMatch("adam");

        assertFalse(readPaths.isEmpty());
        for (String path : readPaths) {
            assertTrue(path.split("/").length >= 3, path);
            assertFalse(path.startsWith("Users/adam/connections"), path);
        }
    }

    @Test
    void unmatch_removesMatchAndChatForBothUsers() {
        Map<String, Object> expected = new HashMap<>();
        expected.put("Chat/chat1", null);
        expected.put("ChatMembers/chat1", null);
        expected.put("Users/me/connections/matches/adam", null);
        expected.put("Users/me/connections/yes/adam", null);
        expected.put("Users/me/connections/nope/adam", true);
        expected.put("Users/adam/connections/matches/me", null);
        expected.put("Users/adam/connections/yes/me", null);
        expected.put("Users/adam/connections/nope/me", true);

        assertEquals(expected, UserProfileFirebase.unmatchUpdates("me", "adam", "chat1"));
    }

    @Test
    void unmatch_withoutChatId_neverTouchesAllChats() {
        assertTrue(UserProfileFirebase.unmatchUpdates("me", "adam", null).keySet().stream()
                .noneMatch(path -> path.startsWith("Chat")));
    }

    private DatabaseReference database() {
        DatabaseReference root = mock(DatabaseReference.class);
        when(root.child(anyString())).thenAnswer(call -> {
            String path = call.getArgument(0);
            DatabaseReference reference = mock(DatabaseReference.class);
            doAnswer(read -> {
                readPaths.add(path);
                DataSnapshot snapshot = mock(DataSnapshot.class);
                when(snapshot.getValue()).thenReturn(database.get(path));
                when(snapshot.exists()).thenReturn(database.containsKey(path));
                when(snapshot.getChildren()).thenReturn(new java.util.ArrayList<>());
                read.<ValueEventListener>getArgument(0).onDataChange(snapshot);
                return null;
            }).when(reference).addListenerForSingleValueEvent(any());
            return reference;
        });
        return root;
    }
}
