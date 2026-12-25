package com.pinder.app.main

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.ui.PinderTheme
import kotlinx.coroutines.launch

enum class Tab(@param:StringRes val title: Int, @param:DrawableRes val icon: Int) {
    SETTINGS(R.string.tab_settings, R.drawable.ic_settings_black_24dp),
    PROFILE(R.string.tab_profile, R.drawable.ic_profile_black_24dp),
    CARDS(R.string.tab_cards, R.drawable.ic_home_black_24dp),
    MATCHES(R.string.tab_matches, R.drawable.ic_chat_black_24dp),
    TAGS(R.string.tab_tags, R.drawable.ic_library_tags_black_24dp)
}

/**
 * Tabs, which can also be changed by swiping, above an ad.
 *
 * @param onOpen called with the first tab and then with every other one that is opened
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainScreen(pager: PagerState, onOpen: (Tab) -> Unit, ad: @Composable () -> Unit, content: @Composable (Tab) -> Unit) {
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    // Hides the keyboard as soon as another tab is chosen
    LaunchedEffect(pager.targetPage) { focus.clearFocus() }
    // Skips the tabs which are only passed on the way
    LaunchedEffect(pager.settledPage) { onOpen(Tab.entries[pager.settledPage]) }
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize().keepScreenOn()) {
        Column(Modifier.safeDrawingPadding()) {
            NavigationBar(containerColor = MaterialTheme.colorScheme.background, windowInsets = WindowInsets(0)) {
                val colors = NavigationBarItemDefaults.colors(selectedIconColor = MaterialTheme.colorScheme.primary, selectedTextColor = MaterialTheme.colorScheme.primary)
                for (tab in Tab.entries) {
                    NavigationBarItem(selected = tab.ordinal == pager.targetPage,
                            onClick = { scope.launch { pager.animateScrollToPage(tab.ordinal) } },
                            icon = { Icon(painterResource(tab.icon), null) },
                            label = { Text(stringResource(tab.title), maxLines = 1) },
                            colors = colors)
                }
            }
            HorizontalPager(pager, Modifier.weight(1f)) { Box(Modifier.fillMaxSize()) { content(Tab.entries[it]) } }
            // The keyboard leaves little space. The ad only shrinks, because a removed one would have to be loaded again
            Box(if (WindowInsets.isImeVisible) Modifier.height(0.dp).clipToBounds() else Modifier) { ad() }
        }
    }
}

@Preview
@Composable
private fun MainPreview() = PinderTheme {
    MainScreen(PagerState(Tab.CARDS.ordinal) { Tab.entries.size }, onOpen = {}, ad = { Text("Ad") }) { Text(it.name) }
}
