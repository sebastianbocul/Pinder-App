package com.pinder.app.profile

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.Lifecycle
import com.pinder.app.DeviceTest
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
