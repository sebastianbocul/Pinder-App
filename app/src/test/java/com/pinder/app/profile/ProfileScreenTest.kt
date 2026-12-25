package com.pinder.app.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.pinder.app.ui.PinderTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class ProfileScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private var text by mutableStateOf<ProfileText?>(ProfileText("Ania", "Bio"))
    private var photos by mutableStateOf<List<String>?>(listOf("a", "b", "c"))
    private var isPhotoSent by mutableStateOf(false)
    private val events = mutableListOf<String>()

    @Test
    fun beforeLoading_nothingCanBeEdited() {
        text = null
        show()
        compose.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()
        compose.onNodeWithText("Your name").assertDoesNotExist()
    }

    @Test
    fun nameAndDescription_canBeEdited() {
        show()
        compose.onNodeWithText("Ania").performScrollTo().performTextReplacement("Anna")
        compose.onNodeWithText("Bio").performScrollTo().performTextReplacement("New bio")
        assertEquals(ProfileText("Anna", "New bio"), text)
        compose.onNodeWithText("7/200").assertExists()
    }

    @Test
    fun emptyName_isPointedOut() {
        show()
        compose.onNodeWithText("Write a name", substring = true).assertDoesNotExist()
        text = ProfileText(" ", "Bio")
        compose.onNodeWithText("Write a name", substring = true).assertExists()
    }

    @Test
    fun withoutPhotos_oneCanOnlyBeAdded() {
        photos = emptyList()
        show()
        compose.onNodeWithText("Delete").assertDoesNotExist()
        compose.onNodeWithText("Main photo").assertDoesNotExist()
        compose.onNodeWithText("Add photo").performClick()
        assertEquals(listOf("add"), events)
    }

    @Test
    fun shownPhoto_canBecomeTheMainOne() {
        show()
        compose.onNodeWithText("Main photo").assertIsDisplayed()
        compose.onNodeWithText("Make main").assertDoesNotExist()
        showPhoto(2)
        compose.onNodeWithText("Main photo").assertDoesNotExist()
        compose.onNodeWithText("Make main").performClick()
        assertEquals(listOf("move 2 0"), events)

        photos = listOf("c", "b", "a")
        compose.onNodeWithText("Main photo").assertIsDisplayed()
    }

    @Test
    fun shownPhoto_isDeletedAfterConfirmation() {
        show()
        showPhoto(1)
        compose.onNodeWithText("Delete").performClick()
        compose.onNodeWithText("Cancel").performClick()
        assertEquals(emptyList<String>(), events)

        compose.onNodeWithText("Delete").performClick()
        compose.onAllNodesWithText("Delete").onLast().performClick()
        assertEquals(listOf("delete 1"), events)
        photos = listOf("a", "c")
        compose.onNodeWithText("Main photo").assertIsDisplayed()
    }

    @Test
    fun addedPhoto_isShown_andButtonsAreForIt() {
        show()
        photos = listOf("a", "b", "c", "d")
        compose.onNodeWithText("Make main").performClick()
        assertEquals(listOf("move 3 0"), events)
    }

    @Test
    fun whileThePhotoIsSent_photosCannotBeChanged() {
        isPhotoSent = true
        show()
        compose.onNodeWithText("Add photo").assertIsNotEnabled()
        compose.onNodeWithText("Delete").assertIsNotEnabled()
    }

    @Test
    fun heldPhoto_canBeDraggedToAnotherPlace() {
        show()
        thumbnail(1).performScrollTo().performTouchInput {
            down(center)
            advanceEventTime(1_000)
            moveBy(Offset(width * 2.4f, 0f))
            up()
        }
        assertEquals(listOf("move 0 2"), events)
        photos = listOf("b", "c", "a")
        // The moved one is still shown
        thumbnail(3).assertIsSelected()
    }

    @Test
    fun photoDroppedOnItsPlace_isNotMoved_andTappedIsShown() {
        show()
        thumbnail(2).performScrollTo().performTouchInput {
            down(center)
            advanceEventTime(1_000)
            moveBy(Offset(width * 0.3f, 0f))
            up()
        }
        assertEquals(emptyList<String>(), events)
        thumbnail(3).performClick().assertIsSelected()
        compose.onNodeWithText("Make main").assertExists()
    }

    @Test
    fun screenReader_hasActionsForTheOrder() {
        show()
        val actions = thumbnail(1).fetchSemanticsNode().config[SemanticsActions.CustomActions]
        assertEquals(listOf("Move later"), actions.map { it.label })
        compose.runOnIdle { actions[0].action() }
        assertEquals(listOf("move 0 1"), events)
    }

    @Test
    @Config(qualifiers = "w891dp-h411dp")
    fun phoneOnItsSide_showsTheWholePhoto() {
        show()
        val photo = compose.onAllNodesWithContentDescription("Your photo").onFirst().getUnclippedBoundsInRoot()
        assertTrue(photo.height < 411.dp)
    }

    @Test
    fun sixPhotos_areTheLimit() {
        photos = List(6) { "$it" }
        show()
        compose.onNodeWithText("Add photo").assertIsNotEnabled()
        compose.onNodeWithText("6 of 6 photos.", substring = true).assertExists()
        // From before the limit
        photos = List(8) { "$it" }
        thumbnail(8).assertExists()
        compose.onNodeWithText("8 of 8 photos.", substring = true).assertExists()
    }

    private fun thumbnail(number: Int) = compose.onNodeWithContentDescription("Photo $number")

    private fun showPhoto(position: Int) {
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(position)
    }

    private fun show() = compose.setContent {
        PinderTheme {
            ProfileScreen(text, photos, isPhotoSent,
                    PhotoActions(onAdd = { events += "add" }, onDelete = { events += "delete $it" }, onMove = { from, to -> events += "move $from $to" }),
                    onEditName = { text = text!!.copy(name = it) },
                    onEditDescription = { text = text!!.copy(description = it) },
                    onBack = { events += "back" })
        }
    }
}
