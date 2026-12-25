package com.pinder.app.ui.chat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.pinder.app.models.ChatObject
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.util.Resource.Status
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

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
        compose.onNodeWithText("You and Adam are a match", substring = true).assertIsDisplayed()

        messages = listOf(theirs("Hello"))
        compose.onNodeWithText("You and Adam are a match", substring = true).assertDoesNotExist()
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
        compose.onNodeWithText("Adam").performClick()
        compose.onNodeWithContentDescription("Back").performClick()

        assertEquals(listOf("profile", "back"), events)
    }

    private fun show() = compose.setContent { Screen() }

    @Composable
    private fun Screen() = PinderTheme {
        ChatScreen("Adam", "default", status, messages,
                onSend = { events += "send $it" }, onOpenProfile = { events += "profile" }, onBack = { events += "back" })
    }

    private fun mine(text: String) = ChatObject(text, true, "default")

    private fun theirs(text: String) = ChatObject(text, false, "default")
}
