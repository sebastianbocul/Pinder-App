package com.pinder.app.settings

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.facebook.login.LoginManager
import com.pinder.app.R
import com.pinder.app.common.BuildVariantsHelper
import com.pinder.app.common.Resource.Status
import com.pinder.app.notifications.rememberNotificationsState

/** @param onSignedOut the whole app should start again */
@Composable
fun SettingsRoute(onSignedOut: () -> Unit, onOpenLooks: () -> Unit, onOpenBlocked: () -> Unit, onBack: () -> Unit,
                  viewModel: SettingsViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    fun signOut() {
        LoginManager.getInstance().logOut()
        viewModel.signOut()
        onSignedOut()
    }
    LaunchedEffect(state.accountDeletion) {
        if (state.accountDeletion?.status == Status.SUCCESS) signOut()
    }
    LaunchedEffect(state.isReportSent) {
        if (!state.isReportSent) return@LaunchedEffect
        Toast.makeText(context, R.string.settings_reported, Toast.LENGTH_SHORT).show()
        viewModel.reportShown()
    }
    val notifications = rememberNotificationsState()
    val actions = SettingsActions(
            onBirthDate = viewModel::setDate,
            // The map is switched off, so nobody is shown on it
            // onShowMyLocation = viewModel::setShowMyLocation,
            onSortByDistance = viewModel::setSortByDistance,
            onOpenLooks = onOpenLooks,
            onAppearance = viewModel::setAppearance,
            onNotifications = if (notifications.areOn) notifications.openSettings else notifications.turnOn,
            onOpenBlocked = onOpenBlocked,
            onReport = viewModel::report,
            onSignOut = ::signOut,
            onDeleteAccount = viewModel::deleteAccount,
            onCloseDeletionError = viewModel::closeAccountDeletionError,
            onRestartMatches = viewModel::restartMatches,
            onMoveLocations = viewModel::addMissingGeofireLocations)
    SettingsScreen(state, stringResource(R.string.version), BuildVariantsHelper.IS_DEBUG, actions, onBack, notifications.areOn)
}
