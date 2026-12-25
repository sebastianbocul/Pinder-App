package com.pinder.app.cards

import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ServerPeopleSearchTest {
    private val server = FakePeopleServer()
    private val search = ServerPeopleSearch(server.functions, "default")
    private val found get() = search.cards.map { it.userId }

    @Test
    fun person_becomesACard() {
        server.answer(answer(FakePeopleServer.person("ewa")))
        findMore()
        assertEquals(Card("ewa", "Name of ewa", "ewa.jpg", listOf("ewa.jpg"), "Female", "01/01/1995", tags = "#bike ",
                mutualTagsMap = mapOf("default" to true, "bike" to true), distance = 11.0, location = "Warsaw", likesMe = true,
                description = "Hello"), search.cards.single())
    }

    @Test
    fun nextPart_startsWhereTheLastOneEnded() {
        val end = mapOf("id" to "ewa", "distance" to 11.2)
        server.answer(answer(FakePeopleServer.person("ewa"), next = end), answer(FakePeopleServer.person("ola")))
        findMore()
        assertTrue(search.hasMore)
        findMore()
        assertFalse(search.hasMore)
        assertEquals(listOf("ewa", "ola"), found)
        assertEquals(listOf(mapOf("tag" to "default", "after" to null), mapOf("tag" to "default", "after" to end)), server.questions)
    }

    @Test
    fun incompletePeople_areSkipped() {
        server.answer(answer(FakePeopleServer.person("ewa") - "name", FakePeopleServer.person("ola") - "distance", FakePeopleServer.person("iga")))
        findMore()
        assertEquals(listOf("iga"), found)
    }

    @Test
    fun failure_canBeRepeated() {
        server.fail()
        assertThrows(IOException::class.java) { findMore() }
        server.answer("nonsense")
        assertThrows(IOException::class.java) { findMore() }
        assertTrue(search.hasMore)
        server.answer(answer(FakePeopleServer.person("ewa")))
        findMore()
        assertEquals(listOf("ewa"), found)
    }

    private fun findMore() = runBlocking { search.findMore() }

    private fun answer(vararg people: Any, next: Any? = null) = mapOf("people" to people.toList(), "next" to next)
}
