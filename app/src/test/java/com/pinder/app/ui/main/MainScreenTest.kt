package com.pinder.app.ui.main

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isNotFocused
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.pinder.app.models.Card
import com.pinder.app.ui.cards.CardsScreen
import com.pinder.app.ui.keepSwipes
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.util.Resource.Status
import com.pinder.app.viewmodels.CardsState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MainScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val opened = mutableListOf<Tab>()

    @Test
    fun firstTab_isShownAboveTheAd() {
        show()
        compose.onNodeWithText("Home").assertIsSelected()
        compose.onNodeWithText("content of CARDS").assertIsDisplayed()
        compose.onNodeWithText("ad").assertIsDisplayed()
        compose.runOnIdle { assertEquals(listOf(Tab.CARDS), opened) }
    }

    @Test
    fun tappedTab_isOpened_withoutThoseBetween() {
        show()
        for ((title, tab) in listOf("Settings" to Tab.SETTINGS, "Tags" to Tab.TAGS, "Profile" to Tab.PROFILE, "Chat" to Tab.MATCHES)) {
            compose.onNodeWithText(title).performClick().assertIsSelected()
            compose.onNodeWithText("content of $tab").assertIsDisplayed()
        }
        compose.runOnIdle { assertEquals(listOf(Tab.CARDS, Tab.SETTINGS, Tab.TAGS, Tab.PROFILE, Tab.MATCHES), opened) }
    }

    @Test
    fun swiping_opensTheNextTab() {
        show()
        compose.onRoot().performTouchInput { swipeLeft() }
        compose.onNodeWithText("Chat").assertIsSelected()
        compose.onRoot().performTouchInput { swipeRight() }
        compose.onRoot().performTouchInput { swipeRight() }
        compose.onNodeWithText("Profile").assertIsSelected()
        compose.runOnIdle { assertEquals(listOf(Tab.CARDS, Tab.MATCHES, Tab.CARDS, Tab.PROFILE), opened) }
    }

    @Test
    fun swipingPhotos_neverChangesTheTab() {
        show {
            HorizontalPager(rememberPagerState { 2 }, Modifier.height(200.dp).testTag("photos").keepSwipes()) { Text("photo $it") }
        }
        repeat(3) { compose.onNodeWithTag("photos").performTouchInput { swipeLeft() } }
        compose.onNodeWithText("photo 1").assertIsDisplayed()
        repeat(3) { compose.onNodeWithTag("photos").performTouchInput { swipeRight() } }
        compose.onNodeWithText("photo 0").assertIsDisplayed()
        compose.onNodeWithText("Home").assertIsSelected()
    }

    @Test
    fun swipingACard_answers_andDoesNotChangeTheTab() {
        val answers = mutableListOf<Boolean>()
        val adam = Card("adam", "Adam", "default", emptyList(), "Male", "01/01/1995", "#bike ", emptyMap(), 5.0, "", false, "")
        show { CardsScreen(CardsState(Status.SUCCESS, listOf(adam)), null, { _, isLiked -> answers += isLiked }, {}, {}) }
        compose.onNodeWithText("Adam, ", substring = true).performTouchInput { swipeLeft() }
        compose.runOnIdle { assertEquals(listOf(false), answers) }
        compose.onNodeWithText("Home").assertIsSelected()
    }

    @Test
    fun changingTheTab_endsWriting() {
        show {
            Column { OutlinedTextField("", {}) }
        }
        compose.onNode(hasSetTextAction()).performClick().assertIsFocused()
        compose.onNodeWithText("Chat").performClick()
        compose.onNodeWithText("Home").performClick()
        compose.onNode(hasSetTextAction()).assert(isNotFocused())
    }

    private fun show(cards: @Composable () -> Unit = { Text("content of CARDS") }) = compose.setContent {
        PinderTheme {
            MainScreen(rememberPagerState(Tab.CARDS.ordinal) { Tab.entries.size }, opened::add, ad = { Text("ad") }) {
                if (it == Tab.CARDS) cards() else Text("content of $it")
            }
        }
    }
}
