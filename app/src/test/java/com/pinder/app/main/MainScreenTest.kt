package com.pinder.app.main

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import com.pinder.app.cards.Card
import com.pinder.app.cards.CardsScreen
import com.pinder.app.cards.CardsUiState
import com.pinder.app.common.Resource.Status
import com.pinder.app.ui.PinderTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MainScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun firstTab_isShown() {
        show()
        compose.onNodeWithText("Discover").assertIsSelected()
        compose.onNodeWithText("content of CARDS").assertIsDisplayed()
    }

    @Test
    fun tappedTab_isOpened() {
        show()
        for ((title, tab) in listOf("Profile" to Tab.PROFILE, "Matches" to Tab.MATCHES, "Discover" to Tab.CARDS)) {
            compose.onNodeWithText(title).performClick().assertIsSelected()
            compose.onNodeWithText("content of $tab").assertIsDisplayed()
        }
    }

    @Test
    fun tab_remembersItsState() {
        show {
            var taps by rememberSaveable { mutableIntStateOf(0) }
            Button(onClick = { taps++ }) { Text("taps $taps") }
        }
        compose.onNodeWithText("taps 0").performClick()
        compose.onNodeWithText("Matches").performClick()
        compose.onNodeWithText("taps 1").assertDoesNotExist()
        compose.onNodeWithText("Discover").performClick()
        compose.onNodeWithText("taps 1").assertIsDisplayed()
    }

    @Test
    fun swipingACard_answers_andDoesNotChangeTheTab() {
        val answers = mutableListOf<Boolean>()
        val adam = Card("adam", "Adam", "default", emptyList(), "Male", "01/01/1995", "", emptyMap(), 5.0, "", false, "")
        show { CardsScreen(CardsUiState(Status.SUCCESS, listOf(adam)), null, { _, isLiked -> answers += isLiked }, {}, {}, {}) }
        compose.onNodeWithText("Adam is close").performTouchInput { swipeLeft() }
        compose.runOnIdle { assertEquals(listOf(false), answers) }
        compose.onNodeWithText("Discover").assertIsSelected()
    }

    @Test
    fun unreadConversations_areCountedOnTheTab() {
        var unread by mutableIntStateOf(0)
        compose.setContent { PinderTheme { MainScreen(Tab.CARDS, onOpen = {}, unreadConversations = unread) {} } }
        compose.onNodeWithContentDescription("unread", substring = true).assertDoesNotExist()
        unread = 1
        compose.onNodeWithContentDescription("1 unread conversation").assertIsDisplayed()
        unread = 3
        compose.onNodeWithContentDescription("3 unread conversations").assertIsDisplayed()
    }

    private fun show(cards: @Composable () -> Unit = { Text("content of CARDS") }) = compose.setContent {
        var tab by remember { mutableStateOf(Tab.CARDS) }
        PinderTheme {
            MainScreen(tab, onOpen = { tab = it }) { if (it == Tab.CARDS) cards() else Text("content of $it") }
        }
    }
}
