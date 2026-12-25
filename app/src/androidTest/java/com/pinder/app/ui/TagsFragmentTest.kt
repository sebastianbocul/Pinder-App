package com.pinder.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.rules.activityScenarioRule
import androidx.test.internal.runner.junit4.AndroidJUnit4ClassRunner
import com.pinder.app.R
import com.pinder.app.StartActivity
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Needs a signed in account without tags, and somebody with tags "default" and "date" who can be found. */
@RunWith(AndroidJUnit4ClassRunner::class)
class TagsFragmentTest {
    @get:Rule
    var activityScenarioRule = activityScenarioRule<StartActivity>()

    @get:Rule
    val compose = createEmptyComposeRule()

    @Before
    fun waitForTheMainScreen() = waitForText("Change tags")

    @Test
    fun isTagEmpty_addTag_changeTagNameGender_checkIfDataChanged_delTag() = repeat(3) {
        openTags()
        addTag("default", "Any")
        editTag("default", "date", "Female")
        editTag("date", "chat", "Male")
        assertNoTag("default")
        assertNoTag("date")
        removeTag("chat")
        waitForText("You have no tags")
    }

    @Test
    fun isTagEmpty_addTag_swipeLeftToDeleteTag() {
        openTags()
        val names = listOf("default", "date", "chat")
        names.forEach { addTag(it, "Any") }
        for (name in names) {
            compose.onNodeWithText("#$name").performTouchInput { swipeLeft() }
            assertNoTag(name)
        }
        // Swiping a tag did not change the tab
        compose.onNodeWithText("You have no tags", substring = true).assertIsDisplayed()
    }

    @Test
    fun isCardsEmpty_addTag_isCardsNotEmpty_removeCard_isCardsEmpty() = repeat(3) {
        compose.onNodeWithContentDescription("Like").assertDoesNotExist()
        openTags()
        addTag("default", "Any")
        addTag("date", "Any")

        openCards()
        waitForText("km away")
        compose.onNodeWithText("km away", substring = true).performClick()
        onView(withId(R.id.userProfileActivity)).check(matches(isDisplayed()))
        pressBack()

        openTags()
        removeTag("default")
        removeTag("date")
        openCards()
        waitForText("Change tags")
    }

    @Test
    fun is_tagsEmpty_editTag_checkIfMatch_goMainCheckIfChanged_delTags_checkIfDeleted() = repeat(3) {
        openTags()
        addTag("default", "Any")
        addTag("date", "Any")
        openCards()
        waitForText("km away")

        openTags()
        editTag("default", "default2222312", "Female")
        editTag("date", "date222132", "Male")
        openCards()
        // Nobody else has tags with these names
        waitForText("Change tags")

        openTags()
        removeTag("default2222312")
        removeTag("date222132")
        openCards()
        waitForText("Change tags")
    }

    private fun openTags() {
        onView(withId(R.id.nav_tags)).perform(click())
        compose.waitUntil(5_000) { compose.onAllNodesWithContentDescription("Add tag").fetchSemanticsNodes().isNotEmpty() }
    }

    private fun openCards() {
        onView(withId(R.id.nav_main)).perform(click())
    }

    private fun addTag(name: String, gender: String) {
        compose.onNodeWithContentDescription("Add tag").performClick()
        saveTag(name, gender)
    }

    private fun editTag(oldName: String, name: String, gender: String) {
        compose.onNodeWithText("#$oldName").performClick()
        saveTag(name, gender)
        assertNoTag(oldName)
    }

    private fun saveTag(name: String, gender: String) {
        compose.onNode(hasSetTextAction()).performTextReplacement(name)
        compose.onNodeWithText(gender).performClick()
        compose.onNodeWithText("Save").performClick()
        waitForText("#$name")
    }

    private fun removeTag(name: String) {
        compose.onNodeWithContentDescription("Remove tag $name").performClick()
        assertNoTag(name)
    }

    private fun assertNoTag(name: String) = compose.waitUntil(5_000) {
        compose.onAllNodesWithText("#$name").fetchSemanticsNodes().isEmpty()
    }

    /** People are loaded from the internet, which takes a different time every time. */
    private fun waitForText(text: String) = compose.waitUntil(15_000) {
        compose.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()
    }
}
