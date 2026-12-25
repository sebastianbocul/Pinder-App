package com.pinder.app.chat

/** Firebase makes the keys of new items from the time, so that they are in order. The time can be read back. */
object PushId {
    private const val LENGTH = 20
    private const val TIME_LENGTH = 8
    private const val CHARACTERS = "-0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ_abcdefghijklmnopqrstuvwxyz"

    /** In milliseconds, or null when the key was not made by Firebase. */
    fun time(key: String): Long? {
        if (key.length != LENGTH || key.any { it !in CHARACTERS }) return null
        return key.take(TIME_LENGTH).fold(0L) { time, character -> time * CHARACTERS.length + CHARACTERS.indexOf(character) }
    }
}
