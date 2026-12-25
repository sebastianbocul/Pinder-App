package com.pinder.login.util

import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo

fun loginGoogle(compose: ComposeTestRule) {
    Thread.sleep(1000)
    compose.onNodeWithText("Continue with Google").performScrollTo().performClick()
    Thread.sleep(5000)
}
