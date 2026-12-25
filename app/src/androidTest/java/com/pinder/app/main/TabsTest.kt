package com.pinder.app.main

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import com.pinder.app.DeviceTest
import kotlin.random.Random
import org.junit.Test

class TabsTest : DeviceTest() {
    private val tabs = mapOf("Settings" to "Sign out", "Profile" to "About you", "Home" to "Change tags", "Chat" to "Matches", "Tags" to "My tags")

    @Test
    fun everyTab_showsItsScreen_inAnyOrder() {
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
        openTab("Tags")
        see("#$TAG")
        app.recreate()
        see("#$TAG")
        see(hasText("Tags") and isSelectable()).assertIsSelected()
    }
}
