package com.pinder.app.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.pinder.app.ui.PinderTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class BlockedScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private var state by mutableStateOf(BlockedUiState(listOf(BlockedPerson("adam", "Adam", null), BlockedPerson("gone", null, null))))
    private val events = mutableListOf<String>()

    @Test
    fun person_isUnblockedAfterConfirmation() {
        show()
        compose.onNodeWithText("Deleted account").assertIsDisplayed()
        compose.onAllNodesWithText("Unblock")[0].performClick()
        compose.onNodeWithText("Unblock Adam?").assertIsDisplayed()
        compose.onNodeWithText("Cancel").performClick()
        assertEquals(emptyList<String>(), events)

        compose.onAllNodesWithText("Unblock")[0].performClick()
        compose.onNode(hasText("Unblock") and hasAnyAncestor(isDialog())).performClick()
        compose.onNodeWithText("Unblock Adam?").assertDoesNotExist()
        assertEquals(listOf("unblock adam"), events)
        state = state.copy(unblocking = setOf("adam"))
        compose.onAllNodesWithText("Unblock")[0].assertIsNotEnabled()
    }

    @Test
    fun loadingNobodyAndFailure_areShown() {
        state = BlockedUiState()
        show()
        compose.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()
        state = BlockedUiState(emptyList())
        compose.onNodeWithText("You have not blocked anybody.").assertIsDisplayed()
        state = BlockedUiState(hasFailed = true)
        compose.onNodeWithText("Try again").performClick()
        assertEquals(listOf("again"), events)
    }

    private fun show() = compose.setContent {
        PinderTheme { BlockedScreen(state, { events += "unblock ${it.id}" }, { events += "again" }, { events += "back" }) }
    }
}
