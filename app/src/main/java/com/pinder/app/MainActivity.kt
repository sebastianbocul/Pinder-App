package com.pinder.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.rememberCoroutineScope
import com.facebook.login.LoginManager
import com.google.android.gms.ads.MobileAds
import com.pinder.app.ui.cards.CardsTab
import com.pinder.app.ui.main.AdBanner
import com.pinder.app.ui.main.MainScreen
import com.pinder.app.ui.main.Tab
import com.pinder.app.ui.matches.MatchesTab
import com.pinder.app.ui.profile.ProfileTab
import com.pinder.app.ui.settings.SettingsTab
import com.pinder.app.ui.tags.TagsTab
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.util.Resource.Status
import com.pinder.app.util.collectWhenStarted
import com.pinder.app.viewmodels.MainViewModel
import com.pinder.app.viewmodels.MatchesViewModel
import com.pinder.app.viewmodels.PopularTagsViewModel
import com.pinder.app.viewmodels.ProfileViewModel
import com.pinder.app.viewmodels.ReportViewModel
import com.pinder.app.viewmodels.SettingsViewModel
import com.pinder.app.viewmodels.TagsViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    @Inject
    lateinit var settingsViewModel: SettingsViewModel

    @Inject
    lateinit var reportViewModel: ReportViewModel

    @Inject
    lateinit var profileViewModel: ProfileViewModel

    @Inject
    lateinit var mainViewModel: MainViewModel

    @Inject
    lateinit var matchesViewModel: MatchesViewModel

    @Inject
    lateinit var tagsViewModel: TagsViewModel

    @Inject
    lateinit var popularTagsViewModel: PopularTagsViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val firstTab = if (intent.getStringExtra("fromActivity") == "chatActivity") Tab.MATCHES else Tab.CARDS
        val ad = FullScreenAd(this)
        MobileAds.initialize(this)
        ad.load()
        mainViewModel.registerForNotifications()
        settingsViewModel.accountDeletion.collectWhenStarted(this) { if (it?.status == Status.SUCCESS) signOut() }
        onBackPressedDispatcher.addCallback(this) { moveTaskToBack(true) }
        enableEdgeToEdge(lightSystemBar, lightSystemBar)
        setContent {
            val pager = rememberPagerState(firstTab.ordinal) { Tab.entries.size }
            val scope = rememberCoroutineScope()
            PinderTheme {
                MainScreen(pager, ::prepare, ad = { AdBanner() }) { tab ->
                    when (tab) {
                        Tab.SETTINGS -> SettingsTab(settingsViewModel, reportViewModel, ::signOut)
                        Tab.PROFILE -> ProfileTab(profileViewModel)
                        Tab.CARDS -> CardsTab(mainViewModel, ad::show, onOpenTags = { scope.launch { pager.animateScrollToPage(Tab.TAGS.ordinal) } })
                        Tab.MATCHES -> MatchesTab(matchesViewModel)
                        Tab.TAGS -> TagsTab(tagsViewModel, popularTagsViewModel)
                    }
                }
            }
        }
    }

    private fun prepare(tab: Tab) {
        if (tab != Tab.PROFILE) profileViewModel.saveText()
        when (tab) {
            Tab.PROFILE -> profileViewModel.loadPhotos()
            // My tags may be different now
            Tab.CARDS -> mainViewModel.findPeople()
            else -> {}
        }
    }

    /** The app goes to the background, which may be the last chance to save. */
    override fun onPause() {
        profileViewModel.saveText()
        super.onPause()
    }

    private fun signOut() {
        LoginManager.getInstance().logOut()
        settingsViewModel.signOut()
        startActivity(Intent(this, StartActivity::class.java).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
    }
}
