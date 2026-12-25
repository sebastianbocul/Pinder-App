package com.pinder.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.ChatActivity
import com.pinder.app.LocationActivity
import com.pinder.app.models.MatchesObject
import com.pinder.app.ui.matches.MatchesScreen
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.viewmodels.MatchesViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MatchesFragment : Fragment() {
    @Inject
    lateinit var matchesViewModel: MatchesViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = ComposeView(requireContext())
        view.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        view.setContent {
            val state by matchesViewModel.state.collectAsStateWithLifecycle()
            PinderTheme {
                MatchesScreen(state,
                        onChooseTag = matchesViewModel::chooseTag,
                        onOpenChat = ::openChat,
                        onOpenMap = { startActivity(Intent(requireContext(), LocationActivity::class.java)) })
            }
        }
        return view
    }

    private fun openChat(match: MatchesObject) {
        startActivity(Intent(requireContext(), ChatActivity::class.java)
                .putExtra("matchId", match.userId)
                .putExtra("matchName", match.name)
                .putExtra("matchImageUrl", match.profileImageUrl))
    }
}
