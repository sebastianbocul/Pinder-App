package com.pinder.app.repository

import com.pinder.app.models.Card
import com.pinder.app.util.Event
import kotlinx.coroutines.flow.StateFlow

interface LikesRepository {
    val newMatch: StateFlow<Event<Card>?>

    /** Also makes a match when the other person likes me already. */
    fun like(card: Card)

    fun dislike(card: Card)
}
