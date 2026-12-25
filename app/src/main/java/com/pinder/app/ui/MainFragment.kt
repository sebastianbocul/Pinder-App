package com.pinder.app.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.ChatActivity
import com.pinder.app.MainFragmentManager
import com.pinder.app.R
import com.pinder.app.UsersProfilesActivity
import com.pinder.app.models.Card
import com.pinder.app.ui.cards.Answer
import com.pinder.app.ui.cards.CardsScreen
import com.pinder.app.ui.cards.NewMatchDialog
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.util.Constants
import com.pinder.app.viewmodels.MainViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainFragment : Fragment() {
    @Inject
    lateinit var mainViewModel: MainViewModel
    private var answersSinceAd = 0
    private var answerFromProfile by mutableStateOf<Answer?>(null)

    private val profile = registerForActivityResult(StartActivityForResult()) { result ->
        val userId = result.data?.getStringExtra(UsersProfilesActivity.USER_ID)
        if (result.resultCode == Activity.RESULT_OK && userId != null) {
            answerFromProfile = Answer(userId, result.data!!.getBooleanExtra(UsersProfilesActivity.IS_LIKED, false))
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = ComposeView(requireContext())
        view.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        view.setContent {
            val state by mainViewModel.state.collectAsStateWithLifecycle()
            val newMatch by mainViewModel.newMatch.collectAsStateWithLifecycle()
            PinderTheme {
                CardsScreen(state, answerFromProfile, ::answer, ::openProfile,
                        onOpenTags = { mainActivity().replaceTabPage(R.id.nav_tags) })
                newMatch?.let { match ->
                    NewMatchDialog(match,
                            onWrite = {
                                mainViewModel.closeNewMatch()
                                openChat(match)
                            },
                            onClose = mainViewModel::closeNewMatch)
                }
            }
        }
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        mainViewModel.fetchDataOrUpdateLocationAndFetchData()
        mainViewModel.updateToken()
    }

    override fun onResume() {
        super.onResume()
        mainViewModel.checkUserStatus()
    }

    private fun answer(card: Card, isLiked: Boolean) {
        answerFromProfile = null
        mainViewModel.removeCard(card)
        if (!isLiked) mainViewModel.dislike(card)
        answersSinceAd++
        if (answersSinceAd < Constants.numberOfCardsPerAd) {
            if (isLiked) mainViewModel.like(card)
            return
        }
        answersSinceAd = 0
        // A new match should appear after the ad, not under it
        mainActivity().showFullScreenAd { if (isLiked) mainViewModel.like(card) }
    }

    private fun openProfile(card: Card) =
            profile.launch(Intent(requireContext(), UsersProfilesActivity::class.java).putExtra("user", card))

    private fun openChat(match: Card) = startActivity(Intent(requireContext(), ChatActivity::class.java)
            .putExtra("matchId", match.userId)
            .putExtra("matchName", match.name)
            .putExtra("matchImageUrl", match.profileImageUrl))

    private fun mainActivity() = requireActivity() as MainFragmentManager
}
