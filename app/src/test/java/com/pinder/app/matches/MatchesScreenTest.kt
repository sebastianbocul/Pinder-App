package com.pinder.app.matches

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.pinder.app.notifications.NotificationsQuestion
import com.pinder.app.ui.PinderTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MatchesScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private var state by mutableStateOf<MatchesUiState?>(null)
    private val events = mutableListOf<String>()

    @Test
    fun whileLoading_theScreenDoesNotSayThereAreNoMatches() {
        show(null)
        compose.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()
        compose.onNodeWithText("No matches yet", substring = true).assertDoesNotExist()
    }

    @Test
    fun withoutMatches_theScreenExplainsWhatToDo() {
        show(MatchesUiState(emptyList(), null, emptyList()))
        compose.onNodeWithText("No matches yet", substring = true).assertIsDisplayed()
        compose.onNodeWithText("All").assertDoesNotExist()
    }

    @Test
    fun matches_areShownInOrder_withTheLastMessage() {
        show(MatchesUiState(emptyList(), null, listOf(match("Ewa", "Hello"), match("Adam", "Hi", mine = true), match("Ola", null))))

        compose.onNodeWithText("Hello").assertIsDisplayed()
        compose.onNodeWithText("You: Hi").assertIsDisplayed()
        assertTrue(top("Ewa") < top("Adam"))
        // Nobody has written to Ola yet
        assertTrue(top("New, say hi!") < top("Ola"))
        assertTrue(top("Ola") < top("Messages"))
        assertTrue(top("Messages") < top("Ewa"))
    }

    @Test
    fun onlyUnreadConversations_areMarked() {
        show(MatchesUiState(emptyList(), null, listOf(match("Ewa", "Hello", unread = true), match("Adam", "Hi"), match("Ola", null))))
        compose.onAllNodesWithContentDescription("New message").assertCountEquals(1)

        state = MatchesUiState(emptyList(), null, listOf(match("Ewa", "Hello"), match("Adam", "Hi")))
        compose.onAllNodesWithContentDescription("New message").assertCountEquals(0)
        compose.onNodeWithText("Hello").assertIsDisplayed()
    }

    @Test
    fun tappedMatch_opensTheirChat() {
        show(MatchesUiState(emptyList(), null, listOf(match("Ewa", "Hello"), match("Adam", "Hi"))))
        compose.onNodeWithText("Adam").performClick()
        assertEquals(listOf("chat Adam"), events)
    }

    @Test
    fun tags_filterMatches_andShowWhichIsChosen() {
        show(MatchesUiState(listOf("bike", "music"), "bike", listOf(match("Ewa", "Hello"))))
        compose.onNodeWithText("#bike").assertIsSelected()
        compose.onNodeWithText("#music").assertIsNotSelected()
        compose.onNodeWithText("All").assertIsNotSelected()

        compose.onNodeWithText("#music").performClick()
        compose.onNodeWithText("All").performClick()
        assertEquals(listOf("tag music", "tag null"), events)
    }

    @Test
    fun withoutAChosenTag_allIsSelected() {
        show(MatchesUiState(listOf("bike"), null, listOf(match("Ewa", "Hello"))))
        compose.onNodeWithText("All").assertIsSelected()
    }

    @Test
    fun map_canBeOpened() {
        show(MatchesUiState(emptyList(), null, emptyList()))
        compose.onNodeWithContentDescription("Map of matches").performClick()
        assertEquals(listOf("map"), events)
    }

    @Test
    fun newMatch_opensTheChat() {
        show(MatchesUiState(emptyList(), null, listOf(match("Ola", null))))
        compose.onNodeWithText("Messages").assertDoesNotExist()
        compose.onNodeWithText("Ola").performClick()
        assertEquals(listOf("chat Ola"), events)
    }

    @Test
    fun questionAboutNotifications_isShownOnlyWhenSomebodyCanWrite() {
        compose.setContent {
            PinderTheme {
                MatchesScreen(state, {}, question = { NotificationsQuestion({ events += "turn on" }, { events += "skip" }, it) })
            }
        }
        state = MatchesUiState(emptyList(), null, emptyList())
        compose.onNodeWithText("Know when somebody writes?").assertDoesNotExist()

        state = MatchesUiState(emptyList(), null, listOf(match("Ewa", null)))
        assertTrue(top("Know when somebody writes?") < top("Ewa"))
        compose.onNodeWithText("Turn on").performClick()
        compose.onNodeWithText("Not now").performClick()
        assertEquals(listOf("turn on", "skip"), events)
    }

    @Test
    fun tagsAndMap_canBeSwitchedOff() {
        compose.setContent { PinderTheme { MatchesScreen(MatchesUiState(listOf("bike"), null, listOf(match("Ewa", "Hello"))), {}) } }
        compose.onNodeWithText("Hello").assertIsDisplayed()
        compose.onNodeWithText("#bike").assertDoesNotExist()
        compose.onNodeWithContentDescription("Map of matches").assertDoesNotExist()
    }

    private fun show(first: MatchesUiState?) {
        state = first
        compose.setContent {
            PinderTheme {
                MatchesScreen(state, onChooseTag = { events += "tag $it" }, onOpenChat = { events += "chat ${it.name}" }, onOpenMap = { events += "map" })
            }
        }
    }

    private fun top(text: String) = compose.onNodeWithText(text).getUnclippedBoundsInRoot().top

    private fun match(name: String, message: String?, mine: Boolean = false, unread: Boolean = false) =
            MatchesObject(name, name, "default", message, mine, unread, "1", listOf("bike"))
}
