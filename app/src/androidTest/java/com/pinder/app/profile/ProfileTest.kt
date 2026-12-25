package com.pinder.app.profile

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.lifecycle.Lifecycle
import com.pinder.app.DeviceTest
import com.pinder.app.LocalFirebase
import org.junit.Test

class ProfileTest : DeviceTest() {
    @Test
    fun text_isSavedAfterGoingBack_andMyTabShowsIt() {
        openApp()
        openProfile()
        replace("Your name", "Ola", "Aleksandra")
        replace("About you", "Always late for the bus", "Bought a bike")
        tapIcon("Back")
        waitForData("Users/$myId/name", "Aleksandra")
        waitForData("Users/$myId/description", "Bought a bike")
        see("Aleksandra, $AGE")
        tap("Edit profile")
        see("Aleksandra")
        see("Bought a bike")
    }

    @Test
    fun text_isSavedWhenTheAppIsHidden() {
        val app = openApp()
        openProfile()
        replace("About you", "Always late for the bus", "Bought a bike")
        app.moveToState(Lifecycle.State.CREATED)
        waitForData("Users/$myId/description", "Bought a bike")
        waitForData("Users/$myId/name", "Ola")
    }

    @Test
    fun emptyName_isNotSaved() {
        openApp()
        openProfile()
        replace("Your name", "Ola", "")
        see("Write a name, or the old one will come back")
        replace("About you", "Always late for the bus", "Bought a bike")
        tapIcon("Back")
        waitForData("Users/$myId/description", "Bought a bike")
        waitForData("Users/$myId/name", "Ola")
        tap("Edit profile")
        see("Ola")
    }

    @Test
    fun photos_canBePutInAnotherOrder() {
        LocalFirebase.update(mapOf("Users/$myId/images" to listOf("a", "b", "c").map { mapOf("name" to it, "uri" to "https://example.com/$it.jpg") },
                "Users/$myId/profileImageUrl" to "https://example.com/a.jpg"))
        openApp()
        openProfile()
        see(hasContentDescription("Photo 1")).performScrollTo().performTouchInput {
            down(center)
            advanceEventTime(1_000)
            repeat(12) { moveBy(Offset(width * 0.2f, 0f)) }
            up()
        }
        waitForData("Users/$myId/profileImageUrl", "https://example.com/b.jpg")
        waitForData("Users/$myId/images/1/name", "c")
        waitForData("Users/$myId/images/2/name", "a")
        see(hasContentDescription("Photo 3")).assertIsSelected()

        tap("Make main")
        waitForData("Users/$myId/images/0/name", "a")
        waitForData("Users/$myId/images/1/name", "b")
    }

    private fun openProfile() {
        openTab("Profile")
        tap("Edit profile")
    }

    private fun replace(field: String, old: String, new: String) {
        // Until it is loaded, there is nothing to replace
        see(old)
        see(hasText(field) and hasSetTextAction()).performScrollTo().performTextReplacement(new)
    }
}
