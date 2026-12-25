package com.pinder.app.main

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.pinder.app.R
import com.pinder.app.ui.PinderTheme
import com.pinder.app.ui.look.LookNavigation
import com.pinder.app.ui.look.LookScreen
import com.pinder.app.ui.look.NavigationItem

enum class Tab(@param:StringRes val title: Int, @param:DrawableRes val icon: Int) {
    CARDS(R.string.tab_cards, R.drawable.ic_discover),
    MATCHES(R.string.tab_matches, R.drawable.ic_chat_black_24dp),
    // Switched off. To bring them back, uncomment them here and in MainRoute
    // TAGS(R.string.tab_tags, R.drawable.ic_library_tags_black_24dp),
    PROFILE(R.string.tab_profile, R.drawable.ic_profile_black_24dp)
}

/** The chosen tab above the buttons which change it. Each tab remembers where it was scrolled to. */
@Composable
fun MainScreen(tab: Tab, onOpen: (Tab) -> Unit, unreadConversations: Int = 0, /* ad: @Composable () -> Unit, */ content: @Composable (Tab) -> Unit) {
    val opened = rememberSaveableStateHolder()
    LookScreen {
        Column(Modifier.safeDrawingPadding()) {
            Box(Modifier.weight(1f)) { opened.SaveableStateProvider(tab) { content(tab) } }
            // ad()
            LookNavigation(Tab.entries.map { NavigationItem(stringResource(it.title), it.icon, isChosen = it == tab, unread = if (it == Tab.MATCHES) unreadConversations else 0, onChoose = { onOpen(it) }) })
        }
    }
}

@Preview
@Composable
private fun MainPreview() = PinderTheme { MainScreen(Tab.CARDS, onOpen = {}) { Text(it.name) } }
