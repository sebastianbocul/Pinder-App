package com.pinder.app.ui.cards

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.ChatActivity
import com.pinder.app.UsersProfilesActivity
import com.pinder.app.models.Card
import com.pinder.app.viewmodels.MainViewModel

private const val CARDS_PER_AD = 10

/** @param showAd runs its argument when the ad is closed */
@Composable
fun CardsTab(viewModel: MainViewModel, showAd: (afterAd: () -> Unit) -> Unit, onOpenTags: () -> Unit) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val newMatch by viewModel.newMatch.collectAsStateWithLifecycle()
    var answersSinceAd by rememberSaveable { mutableIntStateOf(0) }
    var answerFromProfile by remember { mutableStateOf<Answer?>(null) }
    val profile = rememberLauncherForActivityResult(StartActivityForResult()) { result ->
        val userId = result.data?.getStringExtra(UsersProfilesActivity.USER_ID)
        if (result.resultCode == Activity.RESULT_OK && userId != null) {
            answerFromProfile = Answer(userId, result.data!!.getBooleanExtra(UsersProfilesActivity.IS_LIKED, false))
        }
    }
    CardsScreen(state, answerFromProfile,
            onAnswer = { card, isLiked ->
                answerFromProfile = null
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
            onOpenProfile = { profile.launch(Intent(context, UsersProfilesActivity::class.java).putExtra("user", it)) },
            onOpenTags = onOpenTags)
    newMatch?.let { match ->
        NewMatchDialog(match,
                onWrite = {
                    viewModel.closeNewMatch()
                    context.openChat(match)
                },
                onClose = viewModel::closeNewMatch)
    }
}

private fun Context.openChat(match: Card) = startActivity(Intent(this, ChatActivity::class.java)
        .putExtra("matchId", match.userId)
        .putExtra("matchName", match.name)
        .putExtra("matchImageUrl", match.profileImageUrl))
