package com.pinder.app.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class EventTest {
    @Test
    void event_isHandledOnce() {
        Event<String> event = new Event<>("match");

        assertEquals("match", event.getContentIfNotHandled());
        assertNull(event.getContentIfNotHandled());
    }
}
