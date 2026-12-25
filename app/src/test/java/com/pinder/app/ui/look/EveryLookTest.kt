package com.pinder.app.ui.look

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pinder.app.cards.Card
import com.pinder.app.cards.CardsScreen
import com.pinder.app.cards.CardsUiState
import com.pinder.app.cards.NewMatchScreen
import com.pinder.app.chat.ChatObject
import com.pinder.app.chat.ChatScreen
import com.pinder.app.common.Resource.Status
import com.pinder.app.main.MainScreen
import com.pinder.app.main.Tab
import com.pinder.app.matches.MatchesObject
import com.pinder.app.matches.MatchesScreen
import com.pinder.app.matches.MatchesUiState
import com.pinder.app.tags.Preferences
import com.pinder.app.ui.PinderTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.ParameterizedRobolectricTestRunner.Parameters
import org.robolectric.annotation.Config

/** Looks draw the same things in different ways, so all of them have to be usable. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class EveryLookTest(private val look: Look) {
    @get:Rule
    val compose = createComposeRule()

    private val events = mutableListOf<String>()
    private val adam = Card("adam", "Adam", "default", emptyList(), "Male", "01/01/1995", "", emptyMap(), 4.0, "", true, "I like long walks")

    @Test
    fun person_isShownAndCanBeOpened() {
        show { cards() }
        compose.onNode(hasText("4 km away", substring = true)).assertIsDisplayed()
        compose.onNode(hasText("Likes you", substring = true)).assertIsDisplayed()
        compose.onNode(hasText("I like long walks", substring = true)).assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(listOf("open adam"), events) }
    }

    @Test
    fun answers_areGivenWithButtons() {
        show { cards() }
        compose.onNodeWithContentDescription("Dislike").assertIsDisplayed()
        compose.onNodeWithContentDescription("Like").assertIsDisplayed().performClick()
        compose.waitUntil(5_000) { events.isNotEmpty() }
        assertEquals(listOf("adam true"), events)
    }

    @Test
    fun tabs_haveNamesAndAreOpened() {
        show { MainScreen(Tab.MATCHES, onOpen = { events += it.name }) {} }
        compose.tab("Matches").assertIsDisplayed().assertIsSelected()
        compose.tab("Discover").assertIsDisplayed().assertIsNotSelected().performClick()
        compose.tab("Profile").assertIsDisplayed().assertIsNotSelected().performClick()
        assertEquals(listOf("CARDS", "PROFILE"), events)
    }

    @Test
    fun unreadConversations_areCounted() {
        show { MainScreen(Tab.CARDS, onOpen = {}, unreadConversations = 7) {} }
        compose.onNode(hasContentDescription("7 unread conversations") or hasText("(7)", substring = true) or hasContentDescription("(7)", substring = true)).assertIsDisplayed()
    }

    @Test
    fun conversations_areOpened() {
        fun match(name: String, message: String?) = MatchesObject(name, name, "default", message, false, message != null, "1", emptyList())
        show { MatchesScreen(MatchesUiState(emptyList(), null, listOf(match("Ola", null), match("Ewa", "Good morning"), match("Jan", "Hello"), match("Iga", "Hey"))), { events += it.name }) }
        for (text in listOf("Ola", "Good morning", "Hello", "Hey")) compose.onNode(hasText(text, substring = true, ignoreCase = true)).performScrollTo().performClick()
        assertEquals(listOf("Ola", "Ewa", "Jan", "Iga"), events)
    }

    @Test
    fun messages_areShown() {
        show { ChatScreen("Adam", null, Status.SUCCESS, listOf(ChatObject("Hi!", false, null, "1"), ChatObject("Hello", true, null, "2")), {}, { events += "profile" }, {}) }
        compose.onNodeWithText("Hi!").assertIsDisplayed()
        compose.onNodeWithText("Hello").assertIsDisplayed()
        compose.onNode(hasText("Adam", ignoreCase = true)).performClick()
        assertEquals(listOf("profile"), events)
    }

    @Test
    fun newMatch_canBeWrittenTo() {
        show { NewMatchScreen(adam, "default", onWrite = { events += "write" }, onClose = { events += "close" }) }
        compose.onNodeWithText("You and Adam like each other.").assertExists()
        compose.onNodeWithText("Write a message").performScrollTo().performClick()
        compose.onNodeWithText("Keep looking").performScrollTo().performClick()
        assertEquals(listOf("write", "close"), events)
    }

    private fun show(content: @Composable () -> Unit) = compose.setContent { PinderTheme(look, content = content) }

    @Composable
    private fun cards() = CardsScreen(CardsUiState(Status.SUCCESS, listOf(adam), Preferences()), null, { card, isLiked -> events += "${card.userId} $isLiked" },
            { events += "open ${it.userId}" }, {}, {})

    private fun SemanticsNodeInteractionsProvider.tab(name: String) =
            onNode(isSelectable() and (hasText(name, ignoreCase = true) or hasContentDescription(name)))

    companion object {
        @JvmStatic
        @Parameters(name = "{0}")
        fun looks() = Look.entries
    }
}
