package com.pinder.app.tags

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
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w280dp-h740dp")
class PreferencesDialogTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun narrowScreen_doesNotCutAnything() {
        val saved = mutableListOf<Preferences>()
        compose.setContent { PinderTheme { PreferencesDialog(Preferences("Male", 25, 35, 50), { saved += it }, {}) } }
        compose.onNodeWithText("Any").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithText("Save").performClick()
        assertEquals(listOf(Preferences(ANY_GENDER, 25, 35, 50)), saved)
    }
}
