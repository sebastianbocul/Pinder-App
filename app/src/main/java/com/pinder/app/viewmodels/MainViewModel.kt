package com.pinder.app.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pinder.app.models.Card
import com.pinder.app.repository.CardsRepository
import com.pinder.app.repository.LikesRepository
import com.pinder.app.repository.NotificationsRepository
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

class MainViewModel(
        private val cardsRepository: CardsRepository,
        private val likesRepository: LikesRepository,
        private val notificationsRepository: NotificationsRepository) : ViewModel() {
    /** People whose cards were swiped. The repository keeps them until the next search. */
    private val answered = MutableStateFlow(emptySet<String>())

    /** People who like me come first. Null until the search starts. */
    val state: StateFlow<CardsState?> = combine(cardsRepository.foundCards, answered, cardsRepository.nearestFirst) { found, answered, nearestFirst ->
        found?.let { createState(it, answered, nearestFirst) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)

    private val _newMatch = MutableStateFlow<Card?>(null)

    /** Somebody who has just become my match, until [closeNewMatch]. */
    val newMatch: StateFlow<Card?> get() = _newMatch

    init {
        viewModelScope.launch {
            // A new search skips people with an answer, unless matches were restarted
            cardsRepository.foundCards.collect { if (it?.status == Status.LOADING) answered.value = emptySet() }
        }
        viewModelScope.launch {
            likesRepository.newMatch.collect { event -> event?.getContentIfNotHandled()?.let { _newMatch.value = it } }
        }
    }

    private fun createState(found: Resource<List<Card>>, answered: Set<String>, nearestFirst: Boolean): CardsState {
        val cards = found.data.orEmpty().filter { it.userId !in answered }
        val sorted = if (nearestFirst) {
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

    fun findPeople() {
        viewModelScope.launch { cardsRepository.search() }
    }

    fun like(card: Card) = likesRepository.like(card)

    fun dislike(card: Card) = likesRepository.dislike(card)

    fun registerForNotifications() = notificationsRepository.register()
}
