package com.pinder.login

import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ActivityScenario
import androidx.test.internal.runner.junit4.AndroidJUnit4ClassRunner
import com.pinder.app.StartActivity
import com.pinder.app.util.RepeatRule
import com.pinder.app.util.RepeatTest
import com.pinder.login.util.loginEmail
import com.pinder.login.util.loginGoogle
import com.pinder.login.util.logout
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith


@RunWith(AndroidJUnit4ClassRunner::class)
class LoginActivityTest {
    @Rule
    @JvmField
    var repeatRule: RepeatRule = RepeatRule()

    @get:Rule
    val compose = createEmptyComposeRule()


    @Test
    fun test_isActivityInView() {
        val activityScenario = ActivityScenario.launch(StartActivity::class.java)
        logout(compose)
        compose.onNodeWithText("Continue with email").assertExists()
        loginEmail(compose)
    }

    @Test
    fun test_elements_visibility() {
        logout(compose)
        val activityScenario = ActivityScenario.launch(StartActivity::class.java)
        for (text in listOf("Pinder", "Terms and conditions", "Privacy policy", "Continue with email", "Continue with Facebook", "Continue with Google", "Continue with phone")) {
            compose.onNodeWithText(text).assertExists()
        }
        loginEmail(compose)
    }

    @Test
    @RepeatTest(5)
    fun test_loginEmail_goSettings_logout() {
        logout(compose)
        loginEmail(compose)
    }

    @Test
    @RepeatTest(5)
    fun test_loginGoogle_goSettings_logout() {
        logout(compose)
        loginGoogle(compose)
    }
}
