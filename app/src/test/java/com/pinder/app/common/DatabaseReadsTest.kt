package com.pinder.app.common

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.Query
import com.google.firebase.database.ValueEventListener
import com.pinder.app.FakeFirebase
import com.pinder.app.anything
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito.doAnswer
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when` as whenever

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

    /** Firebase does it e.g. when the account was deleted in the meantime. */
    @Test
    fun rememberedValue_isNotReplacedByALaterRefusal() {
        val remembered = mock(DataSnapshot::class.java)
        val query = mock(Query::class.java)
        whenever(query.get()).thenAnswer { FakeFirebase.failed<DataSnapshot>(Exception("Client is offline")) }
        doAnswer {
            val listener = it.getArgument<ValueEventListener>(0)
            listener.onDataChange(remembered)
            listener.onCancelled(mock(DatabaseError::class.java))
        }.`when`(query).addListenerForSingleValueEvent(anything())
        assertSame(remembered, runBlocking { query.read() })
    }

    private fun readName() = runBlocking { firebase.reference("Users/adam/name").read()?.value }
}
