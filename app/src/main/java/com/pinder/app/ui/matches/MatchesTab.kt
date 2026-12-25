package com.pinder.app.ui.matches

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.ChatActivity
import com.pinder.app.LocationActivity
import com.pinder.app.viewmodels.MatchesViewModel

@Composable
fun MatchesTab(viewModel: MatchesViewModel) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    MatchesScreen(state,
            onChooseTag = viewModel::chooseTag,
            onOpenChat = {
                context.startActivity(Intent(context, ChatActivity::class.java)
                        .putExtra("matchId", it.userId)
                        .putExtra("matchName", it.name)
                        .putExtra("matchImageUrl", it.profileImageUrl))
            },
            onOpenMap = { context.startActivity(Intent(context, LocationActivity::class.java)) })
}
