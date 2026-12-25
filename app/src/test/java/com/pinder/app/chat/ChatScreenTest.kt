package com.pinder.app.chat

import android.text.format.DateUtils
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.pinder.app.common.Resource.Status
import com.pinder.app.ui.PinderTheme
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class ChatScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private var status by mutableStateOf(Status.SUCCESS)
    private var messages by mutableStateOf(emptyList<ChatObject>())
    private val events = mutableListOf<String>()
    private val input get() = compose.onNode(hasSetTextAction())
    private val sendButton get() = compose.onNodeWithContentDescription("Send")

    @Test
    fun myMessages_areOnTheRight_andTheirsOnTheLeft() {
        messages = listOf(theirs("Hello"), mine("Hi"))
        show()

        val screen = compose.onRoot().getUnclippedBoundsInRoot()
        val hello = compose.onNodeWithText("Hello").getUnclippedBoundsInRoot()
        val hi = compose.onNodeWithText("Hi").getUnclippedBoundsInRoot()
        assertTrue(hello.right < screen.width / 2)
        assertTrue(hi.left > screen.width / 2)
        assertTrue("The newest message should be the lowest", hi.top > hello.bottom)
    }

    @Test
    fun longMessage_doesNotCoverTheWholeWidth() {
        messages = listOf(mine("long message ".repeat(30)))
        show()

        assertTrue(compose.onNodeWithText("long message", substring = true).getUnclippedBoundsInRoot().left > 50.dp)
    }

    @Test
    fun tooLongMessage_isCut_butNotInTheMiddleOfAnEmoji() {
        show()
        input.performTextReplacement("a".repeat(1_799))
        compose.onNodeWithText("/2000", substring = true).assertDoesNotExist()
        input.performTextReplacement("a".repeat(2_001))
        compose.onNodeWithText("2000/2000").assertExists()
        sendButton.performClick()

        input.performTextReplacement("a".repeat(1_999) + "😀")
        sendButton.performClick()
        assertEquals(listOf(2_000, 1_999), events.map { it.removePrefix("send ").length })
        assertTrue(events.last().endsWith("a"))
    }

    @Test
    fun sentMessage_isPassedOnAndTheFieldIsCleared() {
        show()
        input.performTextInput("See you at 8")
        sendButton.performClick()

        assertEquals(listOf("send See you at 8"), events)
        compose.onNodeWithText("See you at 8").assertDoesNotExist()
        sendButton.assertIsNotEnabled()
    }

    @Test
    fun blankMessage_cannotBeSent() {
        show()
        sendButton.assertIsNotEnabled()
        input.performTextInput("  ")
        sendButton.assertIsNotEnabled()
        input.performTextInput("a")
        sendButton.assertIsEnabled()
    }

    @Test
    fun whileLoading_aMessageCanBeWrittenButNotSent() {
        status = Status.LOADING
        show()
        input.performTextInput("Hi")
        sendButton.assertIsNotEnabled()

        status = Status.SUCCESS
        sendButton.assertIsEnabled()
    }

    @Test
    fun writtenMessage_survivesRotation() {
        val rotation = StateRestorationTester(compose)
        rotation.setContent { Screen() }
        input.performTextInput("Not finished")
        rotation.emulateSavedInstanceStateRestore()

        compose.onNodeWithText("Not finished").assertIsDisplayed()
    }

    @Test
    fun afterUnmatching_messagesStayButNothingCanBeWritten() {
        messages = listOf(theirs("Hello"))
        show()
        status = Status.EMPTY

        compose.onNodeWithText("Hello").assertIsDisplayed()
        compose.onNodeWithText("You are not a match any more", substring = true).assertIsDisplayed()
        input.assertDoesNotExist()
        sendButton.assertDoesNotExist()
    }

    @Test
    fun newChat_encouragesToWrite_untilTheFirstMessage() {
        show()
        compose.onNodeWithText("You and Adam like each other", substring = true).assertIsDisplayed()

        messages = listOf(theirs("Hello"))
        compose.onNodeWithText("You and Adam like each other", substring = true).assertDoesNotExist()
    }

    @Test
    fun loadingError_isShown() {
        status = Status.ERROR
        show()

        compose.onNodeWithText("Messages could not be loaded", substring = true).assertIsDisplayed()
        sendButton.assertIsNotEnabled()
    }

    @Test
    fun longChat_opensAtTheNewestMessage_andShowsNextOnes() {
        messages = List(50) { theirs("message $it") }
        show()
        compose.onNodeWithText("message 49").assertIsDisplayed()

        messages = messages + theirs("one more")
        compose.onNodeWithText("one more").assertIsDisplayed()
    }

    @Test
    fun readingOlderMessages_isInterruptedOnlyByMyOwnMessage() {
        messages = List(50) { theirs("message $it") }
        show()
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(40)
        compose.onNodeWithText("message 9").assertIsDisplayed()

        messages = messages + theirs("from them")
        compose.onNodeWithText("message 9").assertIsDisplayed()

        messages = messages + mine("from me")
        compose.onNodeWithText("from me").assertIsDisplayed()
    }

    @Test
    fun topBar_opensTheProfileAndGoesBack() {
        show()
        events.clear()
        compose.onNodeWithText("Adam").performClick()
        compose.onNodeWithContentDescription("Back").performClick()

        assertEquals(listOf("profile", "back"), events)
    }

    @Test
    fun olderMessages_areLoadedNearTheOldestOne_andDoNotMoveTheRest() {
        messages = List(50) { theirs("message $it") }
        show()
        assertEquals(emptyList<String>(), events)
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(45)
        compose.waitForIdle()
        assertEquals(listOf("older"), events)
        val before = compose.onNodeWithText("message 4").getUnclippedBoundsInRoot().top
        messages = List(30) { mine("older $it") } + messages
        compose.waitForIdle()
        assertEquals(before, compose.onNodeWithText("message 4").getUnclippedBoundsInRoot().top)
        assertEquals(listOf("older"), events)
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp")
    fun time_isShownOnlyAfterABreak() {
        val noon = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 12); set(Calendar.MINUTE, 5) }.timeInMillis
        val day = DateUtils.DAY_IN_MILLIS
        fun at(text: String, time: Long?) = theirs(text).copy(sentAt = time)
        messages = listOf(at("a", 1_500_000_000_000), at("b", noon - day), at("c", noon - day + 60_000), at("d", noon), at("e", noon + 2 * 60 * 60_000), at("f", null))
        show()
        compose.onNodeWithText("Yesterday, 12:05", substring = true).assertExists()
        compose.onNodeWithText("Today, 12:05", substring = true).assertExists()
        compose.onNodeWithText("14 Jul 2017", substring = true).assertExists()
        compose.onNodeWithText("Yesterday, 12:06", substring = true).assertDoesNotExist()
        compose.onAllNodesWithText("Today", substring = true).assertCountEquals(2)
    }

    private fun show() = compose.setContent { Screen() }

    @Composable
    private fun Screen() = PinderTheme {
        ChatScreen("Adam", "default", status, messages,
                onSend = { events += "send $it" }, onOpenProfile = { events += "profile" }, onBack = { events += "back" }, onLoadOlder = { events += "older" })
    }

    private fun mine(text: String) = ChatObject(text, true, "default", text)

    private fun theirs(text: String) = ChatObject(text, false, "default", text)
}
