package com.pinder.app.persistance;

import com.pinder.app.FakeFirebase;
import com.pinder.app.FakePreferences;
import com.pinder.app.models.MatchesObject;
import com.pinder.app.util.SharedPreferencesHelper;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FirebaseMatchesRepositoryTest {
    private final FakeFirebase firebase = new FakeFirebase("me");
    private final FakePreferences phone = new FakePreferences();

    @BeforeEach
    void setup() {
        firebase.set("Users/me/profileImageUrl", "https://example.com/me.jpg");
        firebase.set("Users/adam/name", "Adam");
        firebase.set("Users/adam/profileImageUrl", "https://example.com/adam.jpg");
        match("adam", "chat1", "bike");
    }

    @AfterEach
    void tearDown() {
        firebase.close();
    }

    @Test
    void newMatch_hasNoMessages() {
        MatchesObject adam = matches(load()).get(0);

        assertEquals("adam", adam.getUserId());
        assertEquals("Adam", adam.getName());
        assertEquals("https://example.com/adam.jpg", adam.getProfileImageUrl());
        assertNull(adam.getLastMessage());
        assertEquals("chat1", adam.getSortId());
        assertEquals(Collections.singletonList("bike"), adam.getMutualTags());
        assertFalse(adam.isCreatedByMe());
    }

    @Test
    void lastMessage_isShownAndSetsTheOrder() {
        FirebaseMatchesRepository loaded = load();
        write("chat1", "m1", "adam", "Hello");
        assertEquals("Hello", matches(loaded).get(0).getLastMessage());
        assertFalse(matches(loaded).get(0).isCreatedByMe());

        write("chat1", "m2", "me", "Hi");
        assertEquals(1, matches(loaded).size());
        assertEquals("Hi", matches(loaded).get(0).getLastMessage());
        assertEquals("m2", matches(loaded).get(0).getSortId());
        assertTrue(matches(loaded).get(0).isCreatedByMe());
    }

    @Test
    void profileRememberedFromBeforeTheMatch_doesNotHideMutualTags() {
        firebase.rememberOnPhone("Users/adam", Collections.singletonMap("name", "Adam"));
        assertEquals(Collections.singletonList("bike"), matches(load()).get(0).getMutualTags());
    }

    @Test
    void longConversation_needsOneMessage() {
        for (int i = 1; i <= 5; i++) write("chat1", "m" + i, "adam", "Hello " + i);
        FirebaseMatchesRepository loaded = load();
        assertEquals("Hello 5", matches(loaded).get(0).getLastMessage());
        write("chat1", "m6", "me", "Hi");
        assertEquals("Hi", matches(loaded).get(0).getLastMessage());
    }

    @Test
    void nobodyMatched_givesAnEmptyList() {
        firebase.set("Users/me/connections", null);
        assertEquals(Collections.emptyList(), matches(load()));
    }

    @Test
    void publishedList_isNotChangedLater() {
        FirebaseMatchesRepository loaded = load();
        List<MatchesObject> before = matches(loaded);
        write("chat1", "m1", "adam", "Hello");

        assertNull(before.get(0).getLastMessage());
        assertEquals("Hello", matches(loaded).get(0).getLastMessage());
    }

    @Test
    void someoneMatchedLater_isAdded() {
        FirebaseMatchesRepository loaded = load();
        firebase.set("Users/ewa/name", "Ewa");
        match("ewa", "chat2", "music");

        assertEquals(new HashSet<>(Arrays.asList("adam", "ewa")), ids(loaded));
    }

    @Test
    void unmatchedUser_disappears() {
        firebase.set("Users/ewa/name", "Ewa");
        match("ewa", "chat2", "music");
        FirebaseMatchesRepository loaded = load();
        firebase.set("Users/me/connections/matches/adam", null);

        assertEquals(Collections.singleton("ewa"), ids(loaded));
    }

    @Test
    void deletedAccount_isNotShown() {
        firebase.set("Users/adam", null);
        assertEquals(Collections.emptyList(), matches(load()));
    }

    @Test
    void myPicture_isKeptOnThePhoneForTheChat() {
        load();
        assertEquals("https://example.com/me.jpg", SharedPreferencesHelper.getCurrentProfilePicture(phone.context));
        firebase.set("Users/me/profileImageUrl", "default");
        assertEquals("default", SharedPreferencesHelper.getCurrentProfilePicture(phone.context));
    }

    private FirebaseMatchesRepository load() {
        return new FirebaseMatchesRepository(phone.context, firebase.auth, firebase.database);
    }

    private void match(String id, String chatId, String tag) {
        Map<String, Object> match = new HashMap<>();
        match.put("ChatId", chatId);
        match.put("mutualTags", Collections.singletonMap(tag, true));
        firebase.set("Users/" + id + "/connections/matches/me", match);
        firebase.set("Users/me/connections/matches/" + id, match);
    }

    private void write(String chatId, String messageId, String author, String text) {
        Map<String, Object> message = new HashMap<>();
        message.put("createdByUser", author);
        message.put("text", text);
        firebase.set("Chat/" + chatId + "/" + messageId, message);
    }

    private static List<MatchesObject> matches(FirebaseMatchesRepository loaded) {
        return loaded.getMatches().getValue();
    }

    private static Set<String> ids(FirebaseMatchesRepository loaded) {
        return matches(loaded).stream().map(MatchesObject::getUserId).collect(Collectors.toSet());
    }
}
