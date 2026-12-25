package com.pinder.app.cards

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.main.Route

private const val CARDS_PER_AD = 10

/** @param showAd runs its argument when the ad is closed */
@Composable
fun CardsRoute(viewModel: CardsViewModel, answerFromProfile: Answer?, onAnswerUsed: () -> Unit,
               showAd: (afterAd: () -> Unit) -> Unit, onOpen: (Route) -> Unit, onOpenTags: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var answersSinceAd by rememberSaveable { mutableIntStateOf(0) }
    CardsScreen(state, answerFromProfile,
            onAnswer = { card, isLiked ->
                onAnswerUsed()
                viewModel.removeCard(card)
                if (!isLiked) viewModel.dislike(card)
                answersSinceAd++
                if (answersSinceAd < CARDS_PER_AD) {
                    if (isLiked) viewModel.like(card)
                } else {
                    answersSinceAd = 0
                    // A new match should appear after the ad, not under it
                    showAd { if (isLiked) viewModel.like(card) }
                }
            },
            onOpenProfile = { onOpen(Route.Profile(it.userId, isOnCard = true)) },
            onOpenTags = onOpenTags)
    state.newMatch?.let { match ->
        NewMatchDialog(match,
                onWrite = {
                    viewModel.closeNewMatch()
                    onOpen(Route.Chat(match.userId, match.name, match.profileImageUrl))
                },
                onClose = viewModel::closeNewMatch)
    }
}
