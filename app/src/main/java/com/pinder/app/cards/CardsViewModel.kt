package com.pinder.app.cards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pinder.app.common.Resource
import com.pinder.app.common.Resource.Status
import com.pinder.app.common.whileShown
import com.pinder.app.notifications.NotificationsRepository
import com.pinder.app.settings.PhoneSettings
import com.pinder.app.tags.PREFERENCES_TAG
import com.pinder.app.tags.Preferences
import com.pinder.app.tags.TagsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * @param cards people to show, from the first one: those who like me, then others
 * @param preferences whom I am looking for, or null until they are loaded
 * @param newMatch somebody who has just become my match, until [CardsViewModel.closeNewMatch]
 */
data class CardsUiState(val status: Status = Status.LOADING, val cards: List<Card> = emptyList(),
                        val preferences: Preferences? = null, val newMatch: Card? = null)

@HiltViewModel
class CardsViewModel @Inject constructor(
        private val cardsRepository: CardsRepository,
        private val likesRepository: LikesRepository,
        private val tagsRepository: TagsRepository,
        notificationsRepository: NotificationsRepository,
        private val phoneSettings: PhoneSettings) : ViewModel() {
    /** "default" when I have no photo. */
    val myPhoto: String get() = phoneSettings.myPicture

    /** People whose cards were swiped. The repository keeps them until the next search. */
    private val answered = MutableStateFlow(emptySet<String>())
    private val newMatch = MutableStateFlow<Card?>(null)
    private val preferences = tagsRepository.allTags.map { tags ->
        tags?.run { data?.find { it.tagName == PREFERENCES_TAG }?.let(Preferences::from) ?: Preferences() }
    }

    val uiState: StateFlow<CardsUiState> = combine(cardsRepository.foundCards, answered, cardsRepository.nearestFirst, preferences, newMatch) { found, answered, nearestFirst, preferences, match ->
        createState(found ?: Resource.loading(null), answered, nearestFirst).copy(preferences = preferences, newMatch = match)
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

    /** @param again looks for new people also when my preferences are the same */
    fun findPeople(again: Boolean = false) {
        viewModelScope.launch { cardsRepository.search(again) }
    }

    fun savePreferences(preferences: Preferences) {
        tagsRepository.addTag(preferences.toTag())
        findPeople()
    }

    fun like(card: Card) = likesRepository.like(card)

    fun dislike(card: Card) = likesRepository.dislike(card)
}
