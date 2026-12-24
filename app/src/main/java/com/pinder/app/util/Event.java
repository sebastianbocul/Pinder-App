package com.pinder.app.util;

import androidx.annotation.Nullable;

/**
 * Something that happened once, such as a new match. LiveData repeats its last value to a screen
 * that is created again; an event is shown only the first time.
 */
public class Event<T> {
    private final T content;
    private boolean handled = false;

    public Event(T content) {
        this.content = content;
    }

    @Nullable
    public T getContentIfNotHandled() {
        if (handled) return null;
        handled = true;
        return content;
    }
}
