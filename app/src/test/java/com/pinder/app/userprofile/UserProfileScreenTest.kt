package com.pinder.app.userprofile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pinder.app.cards.Card
import com.pinder.app.common.StringDateToAge
import com.pinder.app.ui.PinderTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class UserProfileScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val adam = UserProfile("Adam", "Male", "14/05/1997", "Warsaw", "I like long walks", 4.6, listOf("bike", "music"), listOf("a.jpg", "b.jpg"))
    private var profile by mutableStateOf<UserProfile?>(adam)
    private val events = mutableListOf<String>()

    @Test
    @Config(qualifiers = "w891dp-h411dp")
    fun phoneOnItsSide_showsTheWholePhotoNextToTheText() {
        show(Relation.CARD)
        val photo = compose.onNodeWithContentDescription("Photo 1 of 2").assertIsDisplayed().getUnclippedBoundsInRoot()
        assertEquals(photo.width.value, photo.height.value, 1f)
        val name = compose.onNodeWithText("Adam, ", substring = true).assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue(name.left > photo.right)
        compose.onNodeWithContentDescription("Like").assertIsDisplayed()
    }

    @Test
    fun profile_isShownWhenItIsLoaded() {
        profile = null
        show(Relation.NOBODY)
        compose.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()

        profile = adam
        for (text in listOf("Adam, ${StringDateToAge().stringDateToAge("14/05/1997")}", "Warsaw · 5 km away", "Male", "#bike", "#music", "I like long walks")) {
            compose.onNodeWithText(text).assertExists()
        }
    }

    @Test
    fun missingFacts_areLeftOut() {
        profile = UserProfile("Adam", "", "01/0M/YYYY", "", "", null, emptyList(), emptyList())
        show(Relation.NOBODY)
        compose.onNodeWithText("Adam").assertExists()
        compose.onNodeWithContentDescription("No photo").assertExists()
    }

    @Test
    fun photos_areChangedWithASwipe() {
        show(Relation.NOBODY)
        compose.onNodeWithContentDescription("Photo 1 of 2").performTouchInput { swipeLeft() }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Photo 2 of 2").assertIsDisplayed()
    }

    @Test
    fun personFromTheCards_canBeAnswered() {
        show(Relation.CARD)
        compose.onNodeWithContentDescription("Dislike").performClick()
        compose.onNodeWithContentDescription("Like").performClick()
        compose.onNodeWithText("Unmatch").assertDoesNotExist()
        assertEquals(listOf("answer false", "answer true"), events)
    }

    @Test
    fun match_isRemovedAfterConfirmation() {
        show(Relation.MATCH)
        compose.onNodeWithContentDescription("Like").assertDoesNotExist()
        compose.onNodeWithText("Unmatch").performClick()
        compose.onNodeWithText("Unmatch Adam?").assertIsDisplayed()
        compose.onNodeWithText("Cancel").performClick()
        assertEquals(emptyList<String>(), events)
    }

    @Test
    fun confirmedUnmatch_isDone() {
        show(Relation.MATCH)
        compose.onNodeWithText("Unmatch").performClick()
        compose.onNode(hasText("Unmatch") and hasAnyAncestor(isDialog())).performClick()
        assertEquals(listOf("unmatch"), events)
    }

    @Test
    fun report_needsAMessage() {
        show(Relation.NOBODY)
        compose.onNodeWithText("Report").performClick()
        compose.onNodeWithText("Send").assertIsNotEnabled()
        compose.onNode(hasSetTextAction()).performTextInput("Rude messages")
        compose.onNodeWithText("Send").performClick()
        compose.onNodeWithText("Report Adam?").assertDoesNotExist()
        assertEquals(listOf("report Rude messages", "block"), events)
    }

    @Test
    fun reportedPerson_canStayVisible() {
        show(Relation.NOBODY)
        compose.onNodeWithText("Report").performClick()
        compose.onNode(hasSetTextAction()).performTextInput("Old photo")
        compose.onNodeWithText("Also block this person").assertIsOn().performClick()
        compose.onNodeWithText("Send").performClick()
        assertEquals(listOf("report Old photo"), events)
    }

    @Test
    fun person_isBlockedAfterConfirmation() {
        show(Relation.CARD)
        compose.onNodeWithText("Block").performClick()
        compose.onNodeWithText("Cancel").performClick()
        assertEquals(emptyList<String>(), events)
        compose.onNodeWithText("Block").performClick()
        compose.onNodeWithText("Block Adam?").assertIsDisplayed()
        compose.onNode(hasText("Block") and hasAnyAncestor(isDialog())).performClick()
        assertEquals(listOf("block"), events)
    }

    @Test
    fun myOwnProfile_cannotBeReported() {
        show(Relation.ME)
        compose.onNodeWithText("Report").assertDoesNotExist()
        compose.onNodeWithText("Block").assertDoesNotExist()
        compose.onNodeWithContentDescription("Back").performClick()
        assertEquals(listOf("back"), events)
    }

    @Test
    fun card_hasTheSameDetails() {
        val card = Card("1", "Adam", "default", listOf("a.jpg", "b.jpg"), "Male", "14/05/1997", "#bike #music ", emptyMap(), 4.6, "Warsaw", true, "I like long walks")
        assertEquals(adam, card.toProfile())
    }

    private fun show(relation: Relation) = compose.setContent {
        PinderTheme {
            UserProfileScreen(profile, relation, UserProfileActions(
                    onBack = { events += "back" },
                    onAnswer = { events += "answer $it" },
                    onUnmatch = { events += "unmatch" },
                    onBlock = { events += "block" },
                    onReport = { events += "report $it" }))
        }
    }
}
