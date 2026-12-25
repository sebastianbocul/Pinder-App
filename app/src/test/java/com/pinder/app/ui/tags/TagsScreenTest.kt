package com.pinder.app.ui.tags

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import com.pinder.app.models.PopularTagsObject
import com.pinder.app.models.TagsObject
import com.pinder.app.ui.theme.PinderTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TagsScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val bike = TagsObject("bike", "Any", "20", "30", "50")
    private val date = TagsObject("date", "Female", "18", "99", "100000")
    private var myTags by mutableStateOf<List<TagsObject>?>(listOf(bike, date))
    private val saved = mutableListOf<Pair<TagsObject?, TagsObject>>()
    private val removed = mutableListOf<TagsObject>()

    @Test
    fun tags_areDescribedByTheirPreferences() {
        show()
        compose.onNodeWithText("#bike").assertIsDisplayed()
        compose.onNodeWithText("Any · 20–30 years · up to 50 km").assertIsDisplayed()
        compose.onNodeWithText("Female · 18–99 years · any distance").assertIsDisplayed()
    }

    @Test
    fun withoutTags_thereIsAnExplanation() {
        myTags = emptyList()
        show()
        compose.onNodeWithText("You have no tags", substring = true).assertIsDisplayed()
    }

    @Test
    fun removeButton_removesThatTag() {
        show()
        compose.onNodeWithContentDescription("Remove tag date").performClick()
        assertEquals(listOf(date), removed)
    }

    @Test
    fun tagSwipedToTheLeft_isRemovedOnce() {
        show()
        compose.onNodeWithText("#bike").performTouchInput { swipeLeft() }
        compose.waitForIdle()
        assertEquals(listOf(bike), removed)
        compose.onNodeWithText("#bike").assertDoesNotExist()
        compose.onNodeWithText("#date").assertIsDisplayed()
    }

    @Test
    fun newTag_isSavedWithDefaultPreferences() {
        show()
        compose.onNodeWithContentDescription("Add tag").performClick()
        nameField().performTextInput(" #Music")
        compose.onNodeWithText("Male").performClick()
        compose.onNodeWithText("Save").performClick()

        assertEquals(listOf(null to TagsObject("music", "Male", "18", "99", "100000")), saved)
        compose.onNodeWithText("New tag").assertDoesNotExist()
    }

    @Test
    fun wrongNames_cannotBeSaved() {
        show()
        compose.onNodeWithContentDescription("Add tag").performClick()
        compose.onNodeWithText("Write a name").assertDoesNotExist()
        for ((name, error) in listOf("" to "Write a name", "Bike" to "You already have this tag",
                "c#" to "A name cannot have . # $ [ ] /", "a/b" to "A name cannot have . # $ [ ] /")) {
            nameField().performTextReplacement(name)
            compose.onNodeWithText("Save").performClick()
            compose.onNodeWithText(error).assertIsDisplayed()
        }
        assertEquals(emptyList<Any>(), saved)
    }

    @Test
    fun tag_canBeEdited_andKeepsItsOtherPreferences() {
        show()
        compose.onNodeWithText("#bike").performClick()
        compose.onNodeWithText("Edit tag").assertIsDisplayed()
        compose.onNodeWithText("Any").assertIsSelected()
        compose.onNodeWithText("Age: 20–30").assertExists()
        nameField().performTextReplacement("cycling")
        compose.onNodeWithText("Female").performClick()
        compose.onNodeWithText("Save").performClick()

        assertEquals(listOf(bike to TagsObject("cycling", "Female", "20", "30", "50")), saved)
    }

    @Test
    fun editedTag_cannotTakeTheNameOfAnotherOne_butCanKeepItsOwn() {
        show()
        compose.onNodeWithText("#bike").performClick()
        nameField().performTextReplacement("date")
        compose.onNodeWithText("Save").performClick()
        compose.onNodeWithText("You already have this tag").assertIsDisplayed()

        nameField().performTextReplacement("bike")
        compose.onNodeWithText("Save").performClick()
        assertEquals(listOf(bike to bike), saved)
    }

    @Test
    fun sliders_changeAgeAndDistance() {
        show()
        compose.onNodeWithText("#bike").performClick()
        slide("Distance: up to 50 km", 200f)
        compose.onNodeWithText("Distance: up to 200 km").assertExists()
        slide("Distance: up to 200 km", 1000f)
        compose.onNodeWithText("Distance: any distance").assertExists()
        compose.onNodeWithText("Save").performClick()

        assertEquals("100000", saved.single().second.distance)
    }

    @Test
    fun cancelledChanges_areNotSaved() {
        show()
        compose.onNodeWithText("#bike").performClick()
        nameField().performTextReplacement("cycling")
        compose.onNodeWithText("Cancel").performClick()
        assertEquals(emptyList<Any>(), saved)
        compose.onNodeWithText("Edit tag").assertDoesNotExist()
    }

    @Test
    fun rotation_keepsTheOpenedTagAndItsChanges() {
        val restoration = StateRestorationTester(compose)
        restoration.setContent { Content() }
        compose.onNodeWithText("#bike").performClick()
        nameField().performTextReplacement("cycling")
        restoration.emulateSavedInstanceStateRestore()

        compose.onNodeWithText("cycling").assertIsDisplayed()
        compose.onNodeWithText("Save").performClick()
        assertEquals("bike", saved.single().first?.tagName)
    }

    @Test
    fun popularTags_showHowManyPeopleUseThem_andCanBeAdded() {
        show()
        compose.onNodeWithText("Popular tags").performClick()
        compose.onNodeWithText("12 people").assertIsDisplayed()
        compose.onNodeWithText("1 person").assertIsDisplayed()
        compose.onNodeWithText("Yours").assertIsDisplayed()

        compose.onNodeWithText("#music").performClick()
        compose.onNodeWithText("New tag").assertIsDisplayed()
        compose.onNodeWithText("Save").performClick()
        assertEquals("music", saved.single().second.tagName)
    }

    private fun nameField() = compose.onNode(hasSetTextAction())

    private fun slide(description: String, value: Float) {
        compose.onNode(hasContentDescription(description) and SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress))
                .performSemanticsAction(SemanticsActions.SetProgress) { it(value) }
    }

    private fun show() = compose.setContent { Content() }

    @Composable
    private fun Content() = PinderTheme {
        TagsScreen(myTags, listOf(PopularTagsObject("bike", 12), PopularTagsObject("music", 1)),
                onSave = { old, new -> saved += old to new },
                onRemove = {
                    removed += it
                    myTags = myTags!! - it
                })
    }
}
