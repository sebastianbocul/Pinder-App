package com.pinder.app.matches

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.main.Route

@Composable
fun MatchesRoute(onOpen: (Route) -> Unit, viewModel: MatchesViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MatchesScreen(state,
            onChooseTag = viewModel::chooseTag,
            onOpenChat = { onOpen(Route.Chat(it.userId, it.name, it.profileImageUrl)) },
            onOpenMap = { onOpen(Route.Map) })
}
