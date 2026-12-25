package com.pinder.app.repository

import androidx.lifecycle.LiveData
import com.pinder.app.models.Card
import com.pinder.app.persistance.MainFirebase
import com.pinder.app.util.Event
import com.pinder.app.util.Resource

class MainRepository(private val mainFirebase: MainFirebase) {
    val cardsArrayLD: LiveData<Resource<ArrayList<Card>>> get() = mainFirebase.cardsArrayLD
    val newMatch: LiveData<Event<Card>> get() = mainFirebase.newMatch
    val sortByDistanceString: String get() = mainFirebase.sortByDistance

    fun fetchDataOrUpdateLocationAndFetchData() = mainFirebase.fetchDataOrUpdateLocationAndFetchData()

    fun like(card: Card) = mainFirebase.like(card)

    fun dislike(card: Card) = mainFirebase.dislike(card)

    fun updateToken() = mainFirebase.updateToken()

    fun checkUserStatus() = mainFirebase.checkUserStatus()
}
