package com.pinder.app;

import com.pinder.app.cards.Card;
import com.pinder.app.matches.MatchesObject;

import android.os.Parcel;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.Mockito.mock;

/**
 * Lists on the screen are refreshed only when their items are no longer equal.
 */
class ModelsTest {
    @Test
    void cards_areComparedByContent() {
        assertEquals(card("adam", 10, true), card("adam", 10, true));
        assertEquals(card("adam", 10, true).hashCode(), card("adam", 10, true).hashCode());
        assertNotEquals(card("adam", 10, true), card("ewa", 10, true));
        assertNotEquals(card("adam", 10, true), card("adam", 11, true));
        assertNotEquals(card("adam", 10, true), card("adam", 10, false));
    }

    @Test
    void matches_areComparedByContent() {
        assertEquals(match("Hi", true), match("Hi", true));
        assertEquals(match("Hi", true).hashCode(), match("Hi", true).hashCode());
        assertNotEquals(match("Hi", true), match("Hello", true));
        assertNotEquals(match("Hi", true), match("Hi", false));
    }

    @Test
    void card_survivesBeingPassedToAnotherScreen() {
        // Reads values in the order in which they were written, like the real one
        ArrayDeque<Object> values = new ArrayDeque<>();
        Parcel parcel = mock(Parcel.class, call -> {
            if (call.getMethod().getName().startsWith("write")) {
                Object value = call.getArgument(0);
                values.add(value instanceof List ? new ArrayList<>((List<?>) value) : value);
                return null;
            }
            return values.poll();
        });
        card("adam", 10, true).writeToParcel(parcel, 0);
        Card copy = Card.CREATOR.createFromParcel(parcel);

        assertEquals("adam", copy.getUserId());
        assertEquals("Name", copy.getName());
        assertEquals("default", copy.getProfileImageUrl());
        assertEquals("Male", copy.getGender());
        assertEquals("01/01/1990", copy.getDateOfBirth());
        assertEquals(10, copy.getDistance());
        assertEquals("Gdynia", copy.getLocation());
        assertEquals("#date ", copy.getTags());
    }

    private static Card card(String id, double distance, boolean likesMe) {
        return new Card(id, "Name", "default", Collections.emptyList(), "Male", "01/01/1990", "#date ",
                Collections.singletonMap("date", true), distance, "Gdynia", likesMe, "");
    }

    private static MatchesObject match(String lastMessage, boolean createdByMe) {
        return new MatchesObject("adam", "Adam", "default", lastMessage, createdByMe, "1", new ArrayList<>());
    }
}
