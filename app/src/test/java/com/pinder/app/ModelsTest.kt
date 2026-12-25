package com.pinder.app

import com.pinder.app.cards.Card
import com.pinder.app.matches.MatchesObject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

/**
 * Lists on the screen are refreshed only when their items are no longer equal.
 */
class ModelsTest {
    @Test
    fun cards_areComparedByContent() {
        assertEquals(card("adam", 10.0, true), card("adam", 10.0, true))
        assertEquals(card("adam", 10.0, true).hashCode(), card("adam", 10.0, true).hashCode())
        assertNotEquals(card("adam", 10.0, true), card("ewa", 10.0, true))
        assertNotEquals(card("adam", 10.0, true), card("adam", 11.0, true))
        assertNotEquals(card("adam", 10.0, true), card("adam", 10.0, false))
    }

    @Test
    fun matches_areComparedByContent() {
        assertEquals(match("Hi", true), match("Hi", true))
        assertEquals(match("Hi", true).hashCode(), match("Hi", true).hashCode())
        assertNotEquals(match("Hi", true), match("Hello", true))
        assertNotEquals(match("Hi", true), match("Hi", false))
    }

    private fun card(id: String, distance: Double, likesMe: Boolean): Card {
        return Card(id, "Name", "default", emptyList(), "Male", "01/01/1990", "#date ",
                mapOf("date" to true), distance, "Gdynia", likesMe, "")
    }

    private fun match(lastMessage: String, createdByMe: Boolean): MatchesObject {
        return MatchesObject("adam", "Adam", "default", lastMessage, createdByMe, false, "1", ArrayList())
    }
}
