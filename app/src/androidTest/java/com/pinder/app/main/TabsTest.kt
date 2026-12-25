package com.pinder.app.main

import android.view.KeyEvent
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.test.platform.app.InstrumentationRegistry
import com.pinder.app.DeviceTest
import kotlin.random.Random
import org.junit.Test

class TabsTest : DeviceTest() {
    private val tabs = mapOf("Discover" to "Look again", "Matches" to "Messages", "Profile" to "Edit profile")

    @Test
    fun everyTab_showsItsScreen_inAnyOrder() {
        addMatch("Adam", messages = arrayOf(false to "Hello"))
        openApp()
        // Always the same order, so that a mistake can be repeated
        val random = Random(1)
        repeat(20) {
            val (tab, content) = tabs.entries.random(random)
            openTab(tab)
            see(hasText(tab) and isSelectable()).assertIsSelected()
            see(content)
        }
    }

    @Test
    fun chosenTab_staysAfterTurningThePhone() {
        val app = openApp()
        openTab("Profile")
        see("Edit profile")
        app.recreate()
        see("Edit profile")
        see(hasText("Profile") and isSelectable()).assertIsSelected()
    }

    @Test
    fun back_goesToTheCardsFirst() {
        openApp()
        openTab("Profile")
        see("Edit profile")
        InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
        see("Look again")
    }
}
