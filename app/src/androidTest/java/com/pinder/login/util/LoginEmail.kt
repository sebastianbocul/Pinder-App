package com.pinder.login.util

import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement

/** The debug version shows the email form at once. */
fun loginEmail(compose: ComposeTestRule) {
    val testUser = "test@test.test"
    val testUserPassword = "dupa12"
    Thread.sleep(1000)
    compose.onNodeWithText("Email").performTextReplacement(testUser)
    compose.onNodeWithText("Password").performTextReplacement(testUserPassword)
    compose.onNodeWithText("Sign in").performScrollTo().performClick()
    Thread.sleep(5000)
}
