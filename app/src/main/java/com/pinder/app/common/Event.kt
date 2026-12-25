package com.pinder.app.common

/**
 * Something that happened once, such as a new match. A StateFlow repeats its last value to a screen
 * that is created again; an event is shown only the first time.
 */
class Event<T>(private val content: T) {
    private var handled = false

    fun getContentIfNotHandled(): T? {
        if (handled) return null
        handled = true
        return content
    }
}
