package com.pinder.app

import android.os.Parcel
import com.pinder.app.cards.Card
import com.pinder.app.matches.MatchesObject
import java.util.ArrayDeque
import kotlinx.parcelize.parcelableCreator
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock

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

    @Test
    fun card_survivesBeingPassedToAnotherScreen() {
        // Reads values in the order in which they were written, like the real one
        val values = ArrayDeque<Any?>()
        val parcel = mock(Parcel::class.java) { call ->
            if (call.method.name.startsWith("write")) {
                val value = call.getArgument<Any?>(0)
                values.add(if (value is List<*>) ArrayList(value) else value)
                null
            } else {
                values.removeFirst()
            }
        }
        card("adam", 10.0, true).writeToParcel(parcel, 0)
        val copy = parcelableCreator<Card>().createFromParcel(parcel)

        assertEquals("adam", copy.userId)
        assertEquals("Name", copy.name)
        assertEquals("default", copy.profileImageUrl)
        assertEquals("Male", copy.gender)
        assertEquals("01/01/1990", copy.dateOfBirth)
        assertEquals(10.0, copy.distance)
        assertEquals("Gdynia", copy.location)
        assertEquals("#date ", copy.tags)
    }

    private fun card(id: String, distance: Double, likesMe: Boolean): Card {
        return Card(id, "Name", "default", emptyList(), "Male", "01/01/1990", "#date ",
                mapOf("date" to true), distance, "Gdynia", likesMe, "")
    }

    private fun match(lastMessage: String, createdByMe: Boolean): MatchesObject {
        return MatchesObject("adam", "Adam", "default", lastMessage, createdByMe, "1", ArrayList())
    }
}
