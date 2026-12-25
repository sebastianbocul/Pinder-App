package com.pinder.app.ui

import android.content.Intent
import android.os.Bundle
import android.preference.PreferenceManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDialogFragment
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.res.stringResource
import androidx.fragment.app.Fragment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.facebook.login.LoginManager
import com.pinder.app.R
import com.pinder.app.StartActivity
import com.pinder.app.ui.dialogs.BugsAndImprovementsDialog
import com.pinder.app.ui.dialogs.LicencesDialog
import com.pinder.app.ui.dialogs.PrivacyDialog
import com.pinder.app.ui.dialogs.TermsDialog
import com.pinder.app.ui.settings.SettingsActions
import com.pinder.app.ui.settings.SettingsScreen
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.util.Resource.Status
import com.pinder.app.util.collectWhenStarted
import com.pinder.app.utils.BuildVariantsHelper
import com.pinder.app.viewmodels.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SettingsFragment : Fragment() {
    @Inject
    lateinit var settingsViewModel: SettingsViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = ComposeView(requireContext())
        view.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        val preferences = PreferenceManager.getDefaultSharedPreferences(requireContext())
        val actions = SettingsActions(
                onBirthDate = settingsViewModel::setDate,
                onShowMyLocation = settingsViewModel::setShowMyLocation,
                onSortByDistance = { settingsViewModel.setSortByDistance(it, preferences) },
                onReport = { show(BugsAndImprovementsDialog()) },
                onPrivacy = { show(PrivacyDialog()) },
                onTerms = { show(TermsDialog()) },
                onLicences = { show(LicencesDialog()) },
                onSignOut = ::signOut,
                onDeleteAccount = settingsViewModel::deleteAccount,
                onCloseDeletionError = settingsViewModel::closeAccountDeletionError,
                onRestartMatches = settingsViewModel::restartMatches,
                onMoveLocations = settingsViewModel::addMissingGeofireLocations)
        view.setContent {
            val state by settingsViewModel.state.collectAsStateWithLifecycle()
            val accountDeletion by settingsViewModel.accountDeletion.collectAsStateWithLifecycle()
            PinderTheme { SettingsScreen(state, accountDeletion, stringResource(R.string.version), BuildVariantsHelper.IS_DEBUG, actions) }
        }
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        settingsViewModel.accountDeletion.collectWhenStarted(viewLifecycleOwner) { if (it?.status == Status.SUCCESS) signOut() }
    }

    private fun show(dialog: AppCompatDialogFragment) = dialog.show(parentFragmentManager, null)

    private fun signOut() {
        LoginManager.getInstance().logOut()
        settingsViewModel.signOut()
        startActivity(Intent(requireContext(), StartActivity::class.java)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
    }
}
