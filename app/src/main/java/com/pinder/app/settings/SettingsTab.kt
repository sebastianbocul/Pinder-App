package com.pinder.app.settings

import android.preference.PreferenceManager
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.R
import com.pinder.app.common.BuildVariantsHelper
import com.pinder.app.common.SharedPreferencesHelper
import com.pinder.app.userprofile.ReportViewModel

@Suppress("DEPRECATION") // The replacement of PreferenceManager is a separate library
@Composable
fun SettingsTab(viewModel: SettingsViewModel, reportViewModel: ReportViewModel, onSignOut: () -> Unit) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val accountDeletion by viewModel.accountDeletion.collectAsStateWithLifecycle()
    var appearance by remember { mutableStateOf(Appearance.saved(context)) }
    val actions = SettingsActions(
            onBirthDate = viewModel::setDate,
            onShowMyLocation = viewModel::setShowMyLocation,
            onSortByDistance = { viewModel.setSortByDistance(it, PreferenceManager.getDefaultSharedPreferences(context)) },
            onAppearance = {
                appearance = it
                SharedPreferencesHelper.setAppearance(context, it.name)
                it.show(context)
            },
            onReport = {
                if (reportViewModel.reportProblem(it)) Toast.makeText(context, R.string.settings_reported, Toast.LENGTH_SHORT).show()
            },
            onSignOut = onSignOut,
            onDeleteAccount = viewModel::deleteAccount,
            onCloseDeletionError = viewModel::closeAccountDeletionError,
            onRestartMatches = viewModel::restartMatches,
            onMoveLocations = viewModel::addMissingGeofireLocations)
    SettingsScreen(state, appearance, accountDeletion, stringResource(R.string.version), BuildVariantsHelper.IS_DEBUG, actions)
}
