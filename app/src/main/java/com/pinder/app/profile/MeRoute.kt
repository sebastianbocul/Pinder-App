package com.pinder.app.profile

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.main.Route

@Composable
fun MeRoute(onOpen: (Route) -> Unit, viewModel: MeViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    MeScreen(state, onEdit = { onOpen(Route.EditProfile) }, onOpenSettings = { onOpen(Route.Settings) })
}
