package com.pinder.app.profile

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pinder.app.ui.PinderTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MeScreenTest {
    @get:Rule
    val compose = createComposeRule()
    private val events = mutableListOf<String>()

    @Test
    fun profileAndSettings_canBeOpened() {
        show(MeUiState("Ania", 29, listOf("a")))
        compose.onNodeWithText("Ania, 29").assertIsDisplayed()
        compose.onNodeWithText("Edit profile").performClick()
        compose.onNodeWithText("Settings").performClick()
        assertEquals(listOf("edit", "settings"), events)
    }

    @Test
    fun withFewPhotos_theScreenAsksForMore() {
        show(MeUiState("Ania", null, listOf("a")))
        compose.onNodeWithText("Ania").assertIsDisplayed()
        compose.onNodeWithText("Add a few photos", substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun withEnoughPhotos_itDoesNot() {
        show(MeUiState("Ania", 29, listOf("a", "b", "c")))
        compose.onNodeWithText("Add a few photos", substring = true).assertDoesNotExist()
    }

    private fun show(state: MeUiState) = compose.setContent {
        PinderTheme { MeScreen(state, onEdit = { events += "edit" }, onOpenSettings = { events += "settings" }) }
    }
}
