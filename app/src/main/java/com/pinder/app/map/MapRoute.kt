package com.pinder.app.map

// The map is switched off, and its libraries are commented out in app/build.gradle
/*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.main.Route

@Composable
fun MapRoute(onOpen: (Route) -> Unit, onBack: () -> Unit, viewModel: MapViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MapScreen(state.me, state.matches,
            onOpenProfile = { onOpen(Route.Profile(it.userId, isOnCard = false)) },
            onOpenChat = { onOpen(Route.Chat(it.userId, it.name, it.profileImageUrl)) },
            onBack = onBack)
}
*/
