package com.pinder.app.repository

import com.pinder.app.models.Card
import com.pinder.app.util.Event
import com.pinder.app.util.Resource
import kotlinx.coroutines.flow.StateFlow

/** Finds people to show on the cards: first those who like me, then others who are near. */
interface MainRepository {
    val foundCards: StateFlow<Resource<ArrayList<Card>>?>
    val newMatch: StateFlow<Event<Card>?>

    /** "true", "false", or "notFound" when the user has not chosen yet. */
    val sortByDistance: String

    fun fetchDataOrUpdateLocationAndFetchData()

    fun like(card: Card)

    fun dislike(card: Card)

    fun updateToken()

    /** Remembers who is signed in, also on the phone, where notifications check it. */
    fun checkUserStatus()
}
