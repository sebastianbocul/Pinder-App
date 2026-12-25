package com.pinder.app.cards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pinder.app.common.Resource
import com.pinder.app.common.Resource.Status
import com.pinder.app.common.whileShown
import com.pinder.app.notifications.NotificationsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * @param cards people to show, from the first one: those who like me, then others
 * @param newMatch somebody who has just become my match, until [CardsViewModel.closeNewMatch]
 */
data class CardsUiState(val status: Status = Status.LOADING, val cards: List<Card> = emptyList(), val newMatch: Card? = null)

@HiltViewModel
class CardsViewModel @Inject constructor(
        private val cardsRepository: CardsRepository,
        private val likesRepository: LikesRepository,
        notificationsRepository: NotificationsRepository) : ViewModel() {
    /** People whose cards were swiped. The repository keeps them until the next search. */
    private val answered = MutableStateFlow(emptySet<String>())
    private val newMatch = MutableStateFlow<Card?>(null)

    val uiState: StateFlow<CardsUiState> = combine(cardsRepository.foundCards, answered, cardsRepository.nearestFirst, newMatch) { found, answered, nearestFirst, match ->
        createState(found ?: Resource.loading(null), answered, nearestFirst).copy(newMatch = match)
    }.stateIn(viewModelScope, whileShown, CardsUiState())

    init {
        notificationsRepository.register()
        viewModelScope.launch {
            // A new search skips people with an answer, unless matches were restarted
            cardsRepository.foundCards.collect { if (it?.status == Status.LOADING) answered.value = emptySet() }
        }
        viewModelScope.launch {
            likesRepository.newMatch.collect { event -> event?.getContentIfNotHandled()?.let { newMatch.value = it } }
        }
    }

    private fun createState(found: Resource<List<Card>>, answered: Set<String>, nearestFirst: Boolean): CardsUiState {
        val cards = found.data.orEmpty().filter { it.userId !in answered }
        val sorted = if (nearestFirst) {
            SortingFunctions.sortCollectionByLikesMeThenDistance(cards)
        } else {
            SortingFunctions.sortCollectionByLikesMe(cards)
        }
        return CardsUiState(found.status, sorted)
    }

    fun removeCard(card: Card) {
        answered.value += card.userId
    }

    fun closeNewMatch() {
        newMatch.value = null
    }

    fun findPeople() {
        viewModelScope.launch { cardsRepository.search() }
    }

    fun like(card: Card) = likesRepository.like(card)

    fun dislike(card: Card) = likesRepository.dislike(card)
}
