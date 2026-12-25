package com.pinder.app.cards

import com.pinder.app.common.Event
import kotlinx.coroutines.flow.StateFlow

interface LikesRepository {
    val newMatch: StateFlow<Event<Card>?>

    /** Also makes a match when the other person likes me already. */
    fun like(card: Card)

    fun dislike(card: Card)

    /** Takes [dislike] back. */
    fun undoDislike(card: Card)
}
