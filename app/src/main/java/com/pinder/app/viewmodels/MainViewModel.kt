package com.pinder.app.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pinder.app.models.Card
import com.pinder.app.repository.MainRepository
import com.pinder.app.util.Resource
import com.pinder.app.util.Resource.Status
import com.pinder.app.util.SortingFunctions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** @param cards people to show, from the first one */
data class CardsState(val status: Status, val cards: List<Card>)

class MainViewModel(private val mainRepository: MainRepository) : ViewModel() {
    /** People whose cards were swiped. The repository keeps them until the next search. */
    private val answered = MutableStateFlow(emptySet<String>())

    /** People who like me come first. Null until the search starts. */
    val state: StateFlow<CardsState?> = combine(mainRepository.foundCards, answered) { found, answered -> found?.let { createState(it, answered) } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)

    private val _newMatch = MutableStateFlow<Card?>(null)

    /** Somebody who has just become my match, until [closeNewMatch]. */
    val newMatch: StateFlow<Card?> get() = _newMatch

    init {
        viewModelScope.launch {
            // A new search skips people with an answer, unless matches were restarted
            mainRepository.foundCards.collect { if (it?.status == Status.LOADING) answered.value = emptySet() }
        }
        viewModelScope.launch {
            mainRepository.newMatch.collect { event -> event?.getContentIfNotHandled()?.let { _newMatch.value = it } }
        }
    }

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
        answered.value += card.userId
    }

    fun closeNewMatch() {
        _newMatch.value = null
    }

    fun fetchDataOrUpdateLocationAndFetchData() = mainRepository.fetchDataOrUpdateLocationAndFetchData()

    fun like(card: Card) = mainRepository.like(card)

    fun dislike(card: Card) = mainRepository.dislike(card)

    fun updateToken() = mainRepository.updateToken()

    fun checkUserStatus() = mainRepository.checkUserStatus()
}
