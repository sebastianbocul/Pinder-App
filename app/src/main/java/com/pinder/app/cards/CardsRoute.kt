package com.pinder.app.cards

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.main.Route
import com.pinder.app.tags.PreferencesDialog

// Ads are switched off. To bring them back, uncomment everything with "ad" here and in MainRoute
// private const val CARDS_PER_AD = 10

@Composable
fun CardsRoute(answerFromProfile: Answer?, onAnswerUsed: () -> Unit, /* showAd: (afterAd: () -> Unit) -> Unit, */ onOpen: (Route) -> Unit,
               viewModel: CardsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // var answersSinceAd by rememberSaveable { mutableIntStateOf(0) }
    var isChoosing by rememberSaveable { mutableStateOf(false) }
    // Does nothing when my preferences have not changed since the last time
    LaunchedEffect(viewModel) { viewModel.findPeople() }
    CardsScreen(state, answerFromProfile,
            onAnswer = { card, isLiked ->
                onAnswerUsed()
                viewModel.removeCard(card)
                if (isLiked) viewModel.like(card) else viewModel.dislike(card, canUndo = answerFromProfile?.isBlocked != true)
                // Instead of the line above:
                // if (!isLiked) viewModel.dislike(card)
                // answersSinceAd++
                // if (answersSinceAd < CARDS_PER_AD) {
                //     if (isLiked) viewModel.like(card)
                // } else {
                //     answersSinceAd = 0
                //     // A new match should appear after the ad, not under it
                //     showAd { if (isLiked) viewModel.like(card) }
                // }
            },
            onOpenProfile = { onOpen(Route.Profile(it.userId, isOnCard = true)) },
            onOpenPreferences = { isChoosing = true },
            onUndo = viewModel::undoDislike,
            onSearchAgain = { viewModel.findPeople(again = true) })
    val preferences = state.preferences
    if (isChoosing && preferences != null) {
        PreferencesDialog(preferences, onClose = { isChoosing = false }, onSave = {
            isChoosing = false
            viewModel.savePreferences(it)
        })
    }
    state.newMatch?.let { match ->
        NewMatchScreen(match, viewModel.myPhoto,
                onWrite = {
                    viewModel.closeNewMatch()
                    onOpen(Route.Chat(match.userId, match.name, match.profileImageUrl))
                },
                onClose = viewModel::closeNewMatch)
    }
}
