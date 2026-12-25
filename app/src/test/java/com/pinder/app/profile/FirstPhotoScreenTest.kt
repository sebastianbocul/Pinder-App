package com.pinder.app.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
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
class FirstPhotoScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val events = mutableListOf<String>()

    @Test
    fun photo_canBeAddedOrSkipped() {
        show(null, isPhotoSent = false)
        tap("Choose a photo")
        tap("Not now")
        assertEquals(listOf("choose", "done"), events)
    }

    @Test
    fun whileThePhotoIsSent_nothingCanBeChosen() {
        show(null, isPhotoSent = true)
        compose.onNodeWithText("Choose a photo").assertIsNotEnabled()
        compose.onNodeWithText("Not now").assertIsNotEnabled()
    }

    @Test
    fun addedPhoto_leadsFurther() {
        var photo by mutableStateOf<String?>(null)
        compose.setContent { PinderTheme { FirstPhotoScreen(photo, false, { photo = "added" }, { events += "done" }) } }
        tap("Choose a photo")
        compose.onNodeWithText("Not now").assertDoesNotExist()
        tap("Continue")
        assertEquals(listOf("done"), events)
    }

    private fun tap(text: String) = compose.onNodeWithText(text).performScrollTo().performClick()

    private fun show(photo: String?, isPhotoSent: Boolean) = compose.setContent {
        PinderTheme { FirstPhotoScreen(photo, isPhotoSent, { events += "choose" }, { events += "done" }) }
    }
}
