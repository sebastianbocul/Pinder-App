package com.pinder.app.ui.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextReplacement
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.viewmodels.ProfileText
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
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
        assertEquals(listOf("main 2"), events)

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
        assertEquals(listOf("main 3"), events)
    }

    @Test
    fun whileThePhotoIsSent_photosCannotBeChanged() {
        isPhotoSent = true
        show()
        compose.onNodeWithText("Add photo").assertIsNotEnabled()
        compose.onNodeWithText("Delete").assertIsNotEnabled()
    }

    private fun showPhoto(position: Int) {
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(position)
    }

    private fun show() = compose.setContent {
        PinderTheme {
            ProfileScreen(text, photos, isPhotoSent,
                    PhotoActions(onAdd = { events += "add" }, onDelete = { events += "delete $it" }, onMakeMain = { events += "main $it" }),
                    onEditName = { text = text!!.copy(name = it) },
                    onEditDescription = { text = text!!.copy(description = it) })
        }
    }
}
