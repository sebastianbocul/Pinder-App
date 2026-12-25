package com.pinder.app.common

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class EventTest {
    @Test
    fun event_isHandledOnce() {
        val event: Event<String> = Event("match")

        assertEquals("match", event.getContentIfNotHandled())
        assertNull(event.getContentIfNotHandled())
    }
}
