package com.pinder.app.repository

import com.pinder.app.models.Card
import com.pinder.app.persistance.MainFirebase
import com.pinder.app.util.Event
import com.pinder.app.util.Resource
import kotlinx.coroutines.flow.StateFlow

class MainRepository(private val mainFirebase: MainFirebase) {
    val foundCards: StateFlow<Resource<ArrayList<Card>>?> get() = mainFirebase.foundCards
    val newMatch: StateFlow<Event<Card>?> get() = mainFirebase.newMatch
    val sortByDistanceString: String get() = mainFirebase.sortByDistance

    fun fetchDataOrUpdateLocationAndFetchData() = mainFirebase.fetchDataOrUpdateLocationAndFetchData()

    fun like(card: Card) = mainFirebase.like(card)

    fun dislike(card: Card) = mainFirebase.dislike(card)

    fun updateToken() = mainFirebase.updateToken()

    fun checkUserStatus() = mainFirebase.checkUserStatus()
}
