package com.pinder.app.ui.settings

import android.preference.PreferenceManager
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.R
import com.pinder.app.utils.BuildVariantsHelper
import com.pinder.app.viewmodels.ReportViewModel
import com.pinder.app.viewmodels.SettingsViewModel

@Suppress("DEPRECATION") // The replacement of PreferenceManager is a separate library
@Composable
fun SettingsTab(viewModel: SettingsViewModel, reportViewModel: ReportViewModel, onSignOut: () -> Unit) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val accountDeletion by viewModel.accountDeletion.collectAsStateWithLifecycle()
    val actions = SettingsActions(
            onBirthDate = viewModel::setDate,
            onShowMyLocation = viewModel::setShowMyLocation,
            onSortByDistance = { viewModel.setSortByDistance(it, PreferenceManager.getDefaultSharedPreferences(context)) },
            onReport = {
                if (reportViewModel.reportProblem(it)) Toast.makeText(context, R.string.settings_reported, Toast.LENGTH_SHORT).show()
            },
            onSignOut = onSignOut,
            onDeleteAccount = viewModel::deleteAccount,
            onCloseDeletionError = viewModel::closeAccountDeletionError,
            onRestartMatches = viewModel::restartMatches,
            onMoveLocations = viewModel::addMissingGeofireLocations)
    SettingsScreen(state, accountDeletion, stringResource(R.string.version), BuildVariantsHelper.IS_DEBUG, actions)
}
