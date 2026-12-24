package com.pinder.app.persistance;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.pinder.app.InstantExecutorExtension;
import com.pinder.app.models.MapUser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(InstantExecutorExtension.class)
class MapFirebaseTest {
    private final Map<String, ValueEventListener> listeners = new HashMap<>();
    private MapFirebase mapFirebase;

    @BeforeEach
    void setup() {
        mapFirebase = new MapFirebase(reference("Users"), "me");
        mapFirebase.start();
        send("Users/me/name", "Ania");
        send("Users/me/location/latitude", 52.0);
        send("Users/me/location/longitude", 21.0);
    }

    @Test
    void onlyNeededFieldsAreRead() {
        sendMatches("adam");
        send("Users/adam/showMyLocation", true);

        TreeSet<String> expected = new TreeSet<>();
        for (String user : new String[]{"me", "adam"}) {
            for (String field : new String[]{"showMyLocation", "name", "profileImageUrl", "location/latitude", "location/longitude"}) {
                expected.add("Users/" + user + "/" + field);
            }
        }
        expected.add("Users/me/connections/matches");
        assertEquals(expected, new TreeSet<>(listeners.keySet()));
    }

    @Test
    void locationOfHiddenMatch_isNeverRead() {
        sendMatches("adam");
        send("Users/adam/showMyLocation", false);

        assertTrue(listeners.containsKey("Users/adam/showMyLocation"));
        assertTrue(listeners.keySet().stream().noneMatch(path -> path.startsWith("Users/adam/location")));
        assertTrue(mapFirebase.getMatches().getValue().isEmpty());
    }

    @Test
    void visibleMatch_isShown_evenWithoutPicture() {
        showAdam();

        List<MapUser> matches = mapFirebase.getMatches().getValue();
        assertEquals(1, matches.size());
        assertEquals("Adam", matches.get(0).getName());
        assertEquals("default", matches.get(0).getProfileImageUrl());
        assertEquals(52.5, matches.get(0).getLatitude());
        assertEquals(21.5, matches.get(0).getLongitude());
    }

    @Test
    void matchWhoHidesLocation_disappears() {
        showAdam();
        send("Users/adam/showMyLocation", false);

        assertTrue(mapFirebase.getMatches().getValue().isEmpty());
        assertTrue(listeners.keySet().stream().noneMatch(path -> path.startsWith("Users/adam/location")));
    }

    @Test
    void removedMatch_disappears() {
        showAdam();
        sendMatches();

        assertTrue(mapFirebase.getMatches().getValue().isEmpty());
        assertTrue(listeners.keySet().stream().noneMatch(path -> path.startsWith("Users/adam")));
    }

    @Test
    void currentUser_isShown_evenWhenHidden() {
        send("Users/me/showMyLocation", false);

        MapUser me = mapFirebase.getCurrentUser().getValue();
        assertEquals("Ania", me.getName());
        assertEquals(52.0, me.getLatitude());
        assertEquals(21.0, me.getLongitude());
    }

    @Test
    void stop_removesEveryListener() {
        showAdam();
        mapFirebase.stop();

        assertTrue(listeners.isEmpty());
    }

    private void showAdam() {
        sendMatches("adam");
        send("Users/adam/showMyLocation", true);
        send("Users/adam/name", "Adam");
        send("Users/adam/location/latitude", 52.5);
        send("Users/adam/location/longitude", 21.5);
    }

    private void sendMatches(String... ids) {
        List<DataSnapshot> children = new ArrayList<>();
        for (String id : ids) {
            DataSnapshot child = mock(DataSnapshot.class);
            when(child.getKey()).thenReturn(id);
            children.add(child);
        }
        DataSnapshot snapshot = mock(DataSnapshot.class);
        when(snapshot.getChildren()).thenReturn(children);
        listeners.get("Users/me/connections/matches").onDataChange(snapshot);
    }

    private void send(String path, Object value) {
        DataSnapshot snapshot = mock(DataSnapshot.class);
        when(snapshot.getValue()).thenReturn(value);
        listeners.get(path).onDataChange(snapshot);
    }

    private DatabaseReference reference(String path) {
        DatabaseReference reference = mock(DatabaseReference.class);
        when(reference.child(anyString())).thenAnswer(call -> reference(path + "/" + call.getArgument(0)));
        when(reference.addValueEventListener(any())).thenAnswer(call -> {
            listeners.put(path, call.getArgument(0));
            return call.getArgument(0);
        });
        doAnswer(call -> listeners.remove(path, call.<ValueEventListener>getArgument(0)))
                .when(reference).removeEventListener(any(ValueEventListener.class));
        return reference;
    }
}
