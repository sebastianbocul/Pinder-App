package com.pinder.app.chat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.main.Route

@Composable
fun ChatRoute(route: Route.Chat, onOpenProfile: () -> Unit, onBack: () -> Unit,
              viewModel: ChatViewModel = hiltViewModel<ChatViewModel, ChatViewModel.Factory> { it.create(route) }) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // Does not run while the app is hidden, because then the state is not collected
    LaunchedEffect(state.messages.lastOrNull()?.id) { viewModel.markAsRead() }
    ChatScreen(route.name, route.imageUrl, state.status, state.messages, onSend = { viewModel.sendMessage(it) }, onOpenProfile, onBack, viewModel::loadOlder)
}
