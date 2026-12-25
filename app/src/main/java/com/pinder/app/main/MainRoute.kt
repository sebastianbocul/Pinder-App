package com.pinder.app.main

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.cards.Answer
import com.pinder.app.cards.CardsRoute
import com.pinder.app.matches.MatchesRoute
import com.pinder.app.profile.MeRoute

/** @param onOpen opens another screen over the tabs */
@Composable
fun MainRoute(firstTab: Tab, answerFromProfile: Answer?, onAnswerUsed: () -> Unit, onOpen: (Route) -> Unit,
              viewModel: MainViewModel = hiltViewModel()) {
    var tab by rememberSaveable { mutableStateOf(firstTab) }
    val unreadConversations by viewModel.unreadConversations.collectAsStateWithLifecycle()
    // Ads are switched off
    // val activity = checkNotNull(LocalActivity.current)
    // val ad = remember { FullScreenAd(activity) }
    // LaunchedEffect(Unit) {
    //     MobileAds.initialize(activity)
    //     ad.load()
    // }
    BackHandler(tab != Tab.CARDS) { tab = Tab.CARDS }
    MainScreen(tab, onOpen = { tab = it }, unreadConversations /* , ad = { AdBanner() } */) {
        when (it) {
            Tab.CARDS -> CardsRoute(answerFromProfile, onAnswerUsed, /* ad::show, */ onOpen)
            Tab.MATCHES -> MatchesRoute(onOpen)
            // Tab.TAGS -> TagsRoute()
            Tab.PROFILE -> MeRoute(onOpen)
        }
    }
}
