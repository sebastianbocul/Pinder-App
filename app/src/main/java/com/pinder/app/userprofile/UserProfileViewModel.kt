package com.pinder.app.userprofile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pinder.app.cards.CardsRepository
import com.pinder.app.common.whileShown
import com.pinder.app.main.Route
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * @param profile null until it is loaded
 * @param isReportSent until [UserProfileViewModel.reportShown]
 */
data class UserProfileUiState(val profile: UserProfile? = null, val relation: Relation = Relation.NOBODY, val isReportSent: Boolean = false)

@HiltViewModel(assistedFactory = UserProfileViewModel.Factory::class)
class UserProfileViewModel @AssistedInject constructor(
        @Assisted private val route: Route.Profile,
        private val userProfileRepository: UserProfileRepository,
        private val reportRepository: ReportRepository,
        cardsRepository: CardsRepository) : ViewModel() {
    private val isMe = route.userId == userProfileRepository.currentUserId

    /** The cards already have the whole profile, for other people it has to be loaded. */
    private val profile: Flow<UserProfile?> = cardsRepository.foundCards.value?.data?.find { route.isOnCard && it.userId == route.userId }
            ?.let { MutableStateFlow(it.toProfile()) }
            ?: userProfileRepository.getProfile(route.userId)
    private val isMatch = if (isMe) MutableStateFlow(false) else userProfileRepository.isMatch(route.userId)
    private val isReportSent = MutableStateFlow(false)

    val uiState: StateFlow<UserProfileUiState> = combine(profile, isMatch, isReportSent) { profile, isMatch, isReportSent ->
        UserProfileUiState(profile, relation(isMatch), isReportSent)
    }.stateIn(viewModelScope, whileShown, UserProfileUiState(relation = relation(null)))

    private fun relation(isMatch: Boolean?) = when {
        isMe -> Relation.ME
        isMatch == true -> Relation.MATCH
        // Only the cards wait for an answer; a chat or the map does not
        route.isOnCard -> Relation.CARD
        else -> Relation.NOBODY
    }

    fun unmatch() = userProfileRepository.unmatch(route.userId)

    fun block() = userProfileRepository.block(route.userId)

    fun report(message: String) {
        if (message.isBlank()) return
        reportRepository.reportUser(route.userId, message.trim(), today())
        isReportSent.value = true
    }

    fun reportShown() {
        isReportSent.value = false
    }

    @AssistedFactory
    interface Factory {
        fun create(route: Route.Profile): UserProfileViewModel
    }
}
