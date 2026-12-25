package com.pinder.app.common

import com.pinder.app.FakeFirebase
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class DatabaseReadsTest {
    private val firebase = FakeFirebase("me")

    @BeforeEach
    fun setup() {
        firebase.set("Users/adam/name", "Adam")
        firebase.rememberOnPhone("Users/adam/name", "Old name")
    }

    @AfterEach
    fun tearDown() = firebase.close()

    @Test
    fun valueOnTheServer_isNewerThanTheRememberedOne() = assertEquals("Adam", readName())

    @Test
    fun withoutAConnection_theRememberedValueIsUsed() {
        firebase.disconnect()
        assertEquals("Old name", readName())
    }

    @Test
    fun refusedValue_isNull() {
        firebase.denyReading("Users/adam")
        assertNull(readName())
    }

    private fun readName() = runBlocking { firebase.reference("Users/adam/name").read()?.value }
}
