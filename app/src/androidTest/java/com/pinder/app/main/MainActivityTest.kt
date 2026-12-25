package com.pinder.app.main

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.internal.runner.junit4.AndroidJUnit4ClassRunner
import com.pinder.app.StartActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Needs a signed in account. */
@RunWith(AndroidJUnit4ClassRunner::class)
class MainActivityTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    @Test
    fun click_randomNavigationButtons() {
        ActivityScenario.launch(StartActivity::class.java)
        Thread.sleep(5000)
        val tabs = listOf("Settings", "Profile", "Home", "Chat", "Tags")
        repeat(50) { compose.onNodeWithText(tabs.random()).performClick() }
    }
}
