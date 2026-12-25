package com.pinder.app.ui.map

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.pinder.app.models.MapUser
import com.pinder.app.ui.theme.PinderTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Google Maps does not work outside a device, so buttons stand for the markers. */
@RunWith(RobolectricTestRunner::class)
class MapScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val adam = MapUser("adam", "Adam", "default", 52.25, 21.0, true)
    private var me by mutableStateOf<MapUser?>(MapUser("me", "Ania", "default", 52.2, 21.0, true))
    private var matches by mutableStateOf(listOf(adam))
    private val events = mutableListOf<String>()

    @Test
    fun tappedMatch_canBeOpenedAndWrittenTo() {
        show()
        compose.onNodeWithText("6 km away").assertDoesNotExist()
        compose.onNodeWithText("marker adam").performClick()
        compose.onNodeWithText("6 km away").assertIsDisplayed().performClick()
        compose.onNodeWithContentDescription("Write a message").performClick()
        assertEquals(listOf("profile adam", "chat adam"), events)
    }

    @Test
    fun tapOnAnEmptyPlace_closesThePerson() {
        show()
        compose.onNodeWithText("marker adam").performClick()
        compose.onNodeWithText("empty place").performClick()
        compose.onNodeWithText("Adam").assertDoesNotExist()
    }

    @Test
    fun matchWhoHidesTheirLocation_disappears() {
        show()
        compose.onNodeWithText("marker adam").performClick()
        matches = emptyList()
        compose.onNodeWithText("Adam").assertDoesNotExist()
    }

    @Test
    fun myMarker_saysWhetherOthersSeeIt() {
        show()
        compose.onNodeWithText("marker me").performClick()
        compose.onNodeWithText("Your matches see you here").assertIsDisplayed()
        compose.onNodeWithContentDescription("Write a message").assertDoesNotExist()

        me = me!!.copy(showsLocation = false)
        compose.onNodeWithText("Only you see it", substring = true).assertIsDisplayed()
    }

    @Test
    fun beforeMyLocationIsKnown_distanceIsNotShown() {
        me = null
        show()
        compose.onNodeWithText("marker adam").performClick()
        compose.onNodeWithText("Adam").assertIsDisplayed()
        compose.onNodeWithText("km away", substring = true).assertDoesNotExist()
        compose.onNodeWithContentDescription("Back").performClick()
        assertEquals(listOf("back"), events)
    }

    private fun show() = compose.setContent {
        PinderTheme {
            MapScreen(me, matches, { events += "profile ${it.userId}" }, { events += "chat ${it.userId}" }, { events += "back" }) { onSelect ->
                Column(Modifier.padding(top = 80.dp)) {
                    for (user in matches + listOfNotNull(me)) TextButton(onClick = { onSelect(user) }) { Text("marker ${user.userId}") }
                    TextButton(onClick = { onSelect(null) }) { Text("empty place") }
                }
            }
        }
    }
}
