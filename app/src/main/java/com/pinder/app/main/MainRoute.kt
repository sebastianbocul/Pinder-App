package com.pinder.app.main

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.facebook.login.LoginManager
import com.google.android.gms.ads.MobileAds
import com.pinder.app.cards.Answer
import com.pinder.app.cards.CardsRoute
import com.pinder.app.cards.CardsViewModel
import com.pinder.app.common.Resource.Status
import com.pinder.app.matches.MatchesRoute
import com.pinder.app.profile.ProfileRoute
import com.pinder.app.profile.ProfileViewModel
import com.pinder.app.settings.SettingsRoute
import com.pinder.app.settings.SettingsViewModel
import com.pinder.app.tags.TagsRoute
import kotlinx.coroutines.launch

/** @param onOpen opens another screen over the tabs */
@Composable
fun MainRoute(firstTab: Tab, answerFromProfile: Answer?, onAnswerUsed: () -> Unit, onOpen: (Route) -> Unit, onSignedOut: () -> Unit) {
    val activity = checkNotNull(LocalActivity.current)
    // Shared with the tabs, because they belong to the same screen
    val cards = hiltViewModel<CardsViewModel>()
    val profile = hiltViewModel<ProfileViewModel>()
    val settings = hiltViewModel<SettingsViewModel>()
    val settingsState by settings.uiState.collectAsStateWithLifecycle()
    val ad = remember { FullScreenAd(activity) }
    val pager = rememberPagerState(firstTab.ordinal) { Tab.entries.size }
    val scope = rememberCoroutineScope()

    fun signOut() {
        LoginManager.getInstance().logOut()
        settings.signOut()
        onSignedOut()
    }

    LaunchedEffect(Unit) {
        MobileAds.initialize(activity)
        ad.load()
    }
    LaunchedEffect(settingsState.accountDeletion) {
        if (settingsState.accountDeletion?.status == Status.SUCCESS) signOut()
    }
    // The app goes to the background, which may be the last chance to save
    LifecycleResumeEffect(profile) { onPauseOrDispose { profile.saveText() } }

    fun prepare(tab: Tab) {
        if (tab != Tab.PROFILE) profile.saveText()
        when (tab) {
            Tab.PROFILE -> profile.loadPhotos()
            // My tags may be different now
            Tab.CARDS -> cards.findPeople()
            else -> {}
        }
    }
    MainScreen(pager, ::prepare, ad = { AdBanner() }) { tab ->
        when (tab) {
            Tab.SETTINGS -> SettingsRoute(settings, ::signOut)
            Tab.PROFILE -> ProfileRoute(profile)
            Tab.CARDS -> CardsRoute(cards, answerFromProfile, onAnswerUsed, ad::show, onOpen,
                    onOpenTags = { scope.launch { pager.animateScrollToPage(Tab.TAGS.ordinal) } })
            Tab.MATCHES -> MatchesRoute(onOpen)
            Tab.TAGS -> TagsRoute()
        }
    }
}
