package com.pinder.login.util

import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import com.pinder.app.StartActivity

fun logout(compose: ComposeTestRule) {
    val activityScenario = ActivityScenario.launch(StartActivity::class.java)
    Thread.sleep(5000);
    compose.onNodeWithText("Settings").performClick()
    Thread.sleep(1000);

    compose.onNodeWithText("Sign out").performScrollTo().performClick()
    Thread.sleep(3000);
}