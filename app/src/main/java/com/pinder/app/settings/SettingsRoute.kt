package com.pinder.app.settings

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.R
import com.pinder.app.common.BuildVariantsHelper

@Composable
fun SettingsRoute(viewModel: SettingsViewModel, onSignOut: () -> Unit) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.isReportSent) {
        if (!state.isReportSent) return@LaunchedEffect
        Toast.makeText(context, R.string.settings_reported, Toast.LENGTH_SHORT).show()
        viewModel.reportShown()
    }
    val actions = SettingsActions(
            onBirthDate = viewModel::setDate,
            onShowMyLocation = viewModel::setShowMyLocation,
            onSortByDistance = viewModel::setSortByDistance,
            onAppearance = viewModel::setAppearance,
            onReport = viewModel::report,
            onSignOut = onSignOut,
            onDeleteAccount = viewModel::deleteAccount,
            onCloseDeletionError = viewModel::closeAccountDeletionError,
            onRestartMatches = viewModel::restartMatches,
            onMoveLocations = viewModel::addMissingGeofireLocations)
    SettingsScreen(state, stringResource(R.string.version), BuildVariantsHelper.IS_DEBUG, actions)
}
