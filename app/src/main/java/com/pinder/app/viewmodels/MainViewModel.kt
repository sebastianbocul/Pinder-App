package com.pinder.app.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.pinder.app.models.Card
import com.pinder.app.repository.MainRepository
import com.pinder.app.util.Resource
import com.pinder.app.util.Resource.Status
import com.pinder.app.util.SortingFunctions

/** @param cards people to show, from the first one */
data class CardsState(val status: Status, val cards: List<Card>)

class MainViewModel(private val mainRepository: MainRepository) : ViewModel() {
    /** People whose cards were swiped. The repository keeps them until the next search. */
    private val answered = MutableLiveData(emptySet<String>())

    /** People who like me come first. Has no value until the search starts. */
    val state: LiveData<CardsState> = MediatorLiveData<CardsState>().apply {
        val found = mainRepository.cardsArrayLD
        fun update() {
            value = createState(found.value ?: return, answered.value.orEmpty())
        }
        addSource(found) {
            // A new search skips people with an answer, unless matches were restarted
            if (it.status == Status.LOADING) answered.value = emptySet()
            update()
        }
        addSource(answered) { update() }
    }

    private val newMatchLD: MediatorLiveData<Card?> = MediatorLiveData<Card?>().apply {
        addSource(mainRepository.newMatch) { event -> event.getContentIfNotHandled()?.let { value = it } }
    }

    /** Somebody who has just become my match, until [closeNewMatch]. */
    val newMatch: LiveData<Card?> get() = newMatchLD

    private fun createState(found: Resource<ArrayList<Card>>, answered: Set<String>): CardsState {
        val cards = found.data.orEmpty().filter { it.userId !in answered }
        val sorted = if (mainRepository.sortByDistanceString == "true") {
            SortingFunctions.sortCollectionByLikesMeThenDistance(cards)
        } else {
            SortingFunctions.sortCollectionByLikesMe(cards)
        }
        return CardsState(found.status, sorted)
    }

    fun removeCard(card: Card) {
        answered.value = answered.value.orEmpty() + card.userId
    }

    fun closeNewMatch() {
        newMatchLD.value = null
    }

    fun fetchDataOrUpdateLocationAndFetchData() = mainRepository.fetchDataOrUpdateLocationAndFetchData()

    fun like(card: Card) = mainRepository.like(card)

    fun dislike(card: Card) = mainRepository.dislike(card)

    fun updateToken() = mainRepository.updateToken()

    fun checkUserStatus() = mainRepository.checkUserStatus()
}
