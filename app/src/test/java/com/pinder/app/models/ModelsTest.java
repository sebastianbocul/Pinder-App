package com.pinder.app.models;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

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

    private static Card card(String id, double distance, boolean likesMe) {
        return new Card(id, "Name", "default", Collections.emptyList(), "Male", "01/01/1990", "#date ",
                Collections.singletonMap("date", true), distance, "Gdynia", likesMe, "");
    }

    private static MatchesObject match(String lastMessage, boolean createdByMe) {
        return new MatchesObject("adam", "Adam", "default", lastMessage, createdByMe, "1", new ArrayList<>());
    }
}
