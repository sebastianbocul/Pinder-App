package com.pinder.app.matches

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.chat.ChatActivity
import com.pinder.app.map.LocationActivity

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
