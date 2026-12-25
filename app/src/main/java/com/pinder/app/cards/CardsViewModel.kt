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
 * @param disliked the last person, when they were disliked, and it can be undone
 */
data class CardsUiState(val status: Status = Status.LOADING, val cards: List<Card> = emptyList(),
                        val preferences: Preferences? = null, val newMatch: Card? = null, val disliked: Card? = null)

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
    private val undo = MutableStateFlow(Undo())
    private val newMatch = MutableStateFlow<Card?>(null)
    private val preferences = tagsRepository.allTags.map { tags ->
        tags?.run { data?.find { it.tagName == PREFERENCES_TAG }?.let(Preferences::from) ?: Preferences() }
    }

    private val found = combine(cardsRepository.foundCards, cardsRepository.hasMore) { found, hasMore ->
        Pair(found ?: Resource.loading<List<Card>>(null), hasMore)
    }

    val uiState: StateFlow<CardsUiState> = combine(found, combine(answered, undo, ::Pair), cardsRepository.nearestFirst, preferences, newMatch) { (found, hasMore), (answered, undo), nearestFirst, preferences, match ->
        createState(found, hasMore, answered, undo, nearestFirst).copy(preferences = preferences, newMatch = match)
    }.stateIn(viewModelScope, whileShown, CardsUiState())

    init {
        notificationsRepository.register()
        viewModelScope.launch {
            // A new search skips people with an answer, unless matches were restarted
            cardsRepository.foundCards.collect {
                if (it?.status != Status.LOADING) return@collect
                answered.value = emptySet()
                undo.value = Undo()
            }
        }
        viewModelScope.launch {
            // Before the last card, so that nobody waits
            combine(found, answered) { _, _ -> }.collect { if (needsMore()) cardsRepository.loadMore() }
        }
        viewModelScope.launch {
            likesRepository.newMatch.collect { event -> event?.getContentIfNotHandled()?.let { newMatch.value = it } }
        }
    }

    /** Looks at the current values, because they can change while the previous people are loaded. */
    private fun needsMore(): Boolean {
        val found = cardsRepository.foundCards.value ?: return false
        return found.status == Status.SUCCESS && cardsRepository.hasMore.value && found.data.orEmpty().count { it.userId !in answered.value } <= FEW
    }

    private fun createState(found: Resource<List<Card>>, hasMore: Boolean, answered: Set<String>, undo: Undo, nearestFirst: Boolean): CardsUiState {
        val cards = found.data.orEmpty().filter { it.userId !in answered }
        val sorted = if (nearestFirst) {
            SortingFunctions.sortCollectionByLikesMeThenDistance(cards)
        } else {
            SortingFunctions.sortCollectionByLikesMe(cards)
        }
        return CardsUiState(if (sorted.isEmpty() && hasMore) Status.LOADING else found.status, sorted.sortedByDescending { it.userId == undo.returnedId }, disliked = undo.disliked)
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

    fun like(card: Card) {
        undo.value = Undo()
        likesRepository.like(card)
    }

    /** @param canUndo false when the person was blocked */
    fun dislike(card: Card, canUndo: Boolean = true) {
        undo.value = Undo(disliked = card.takeIf { canUndo })
        likesRepository.dislike(card)
    }

    /** The last disliked person comes back as the first one. */
    fun undoDislike() {
        val card = undo.value.disliked ?: return
        likesRepository.undoDislike(card)
        undo.value = Undo(returnedId = card.userId)
        answered.value -= card.userId
    }

    /** @param returnedId who came back, and so is shown first */
    private data class Undo(val disliked: Card? = null, val returnedId: String? = null)

    private companion object {
        /** More people are looked for when only so many cards are left. */
        const val FEW = 5
    }
}
