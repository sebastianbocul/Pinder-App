package com.pinder.app.userprofile

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.R
import com.pinder.app.main.Route

@Composable
fun UserProfileRoute(route: Route.Profile, onBack: () -> Unit, onAnswer: (isLiked: Boolean) -> Unit, onUnmatched: () -> Unit, onBlocked: () -> Unit,
                     viewModel: UserProfileViewModel = hiltViewModel<UserProfileViewModel, UserProfileViewModel.Factory> { it.create(route) }) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.isReportSent) {
        if (!state.isReportSent) return@LaunchedEffect
        Toast.makeText(context, R.string.user_reported, Toast.LENGTH_SHORT).show()
        viewModel.reportShown()
    }
    UserProfileScreen(state.profile, state.relation, UserProfileActions(
            onBack = onBack,
            onAnswer = onAnswer,
            onUnmatch = {
                viewModel.unmatch()
                onUnmatched()
            },
            onBlock = {
                viewModel.block()
                Toast.makeText(context, context.getString(R.string.user_blocked, state.profile?.name.orEmpty()), Toast.LENGTH_SHORT).show()
                onBlocked()
            },
            onReport = viewModel::report))
}
