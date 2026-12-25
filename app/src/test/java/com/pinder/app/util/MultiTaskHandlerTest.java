package com.pinder.app.util;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MultiTaskHandlerTest {
    private final AtomicInteger completed = new AtomicInteger();
    private final MultiTaskHandler handler = new MultiTaskHandler(2) {
        @Override
        protected void onAllTasksCompleted() {
            completed.incrementAndGet();
        }
    };

    @Test
    void reportsOnce_afterTheLastTask() {
        handler.taskComplete();
        assertEquals(0, completed.get());
        handler.taskComplete();
        assertEquals(1, completed.get());
        handler.taskComplete();
        assertEquals(1, completed.get());
    }
}
