package com.pinder.app.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.pinder.app.ui.PinderTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LoginScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private var inProgress by mutableStateOf<SignInMethod?>(null)
    private var isCodeSent by mutableStateOf(false)
    private val events = mutableListOf<String>()

    @Test
    fun email_needsAllFields() {
        show()
        compose.onNodeWithText("Email").assertDoesNotExist()
        tap("Continue with email")
        compose.onNodeWithText("Sign in").assertIsNotEnabled()
        compose.onNodeWithText("Email").performTextInput(" ania@example.com ")
        compose.onNodeWithText("Password").performTextInput("secret")
        tap("Sign in")
        tap("Create an account")
        assertEquals(listOf("email ania@example.com secret", "register"), events)
    }

    @Test
    fun forgottenPassword_needsOnlyTheEmail() {
        show(SignInMethod.EMAIL)
        compose.onNodeWithText("Forgot your password?").assertIsNotEnabled()
        compose.onNodeWithText("Email").performTextInput(" ania@example.com ")
        tap("Forgot your password?")
        assertEquals(listOf("reset ania@example.com"), events)
    }

    @Test
    fun onlyOneForm_isOpen() {
        show(SignInMethod.EMAIL)
        compose.onNodeWithText("Email").assertExists()
        tap("Continue with phone")
        compose.waitForIdle()
        compose.onNodeWithText("Email").assertDoesNotExist()
        compose.onNodeWithText("Send code").assertExists()
        tap("Continue with phone")
        compose.waitForIdle()
        compose.onNodeWithText("Send code").assertDoesNotExist()
    }

    @Test
    fun phone_asksForTheCodeAfterItIsSent() {
        show(SignInMethod.PHONE)
        compose.onNodeWithText("Send code").assertIsNotEnabled()
        compose.onNodeWithText("Phone number", substring = true).performTextInput("+48 123456789")
        tap("Send code")
        compose.onNodeWithText("Code from the message").assertDoesNotExist()

        isCodeSent = true
        compose.onNodeWithText("Code from the message").performTextInput("123456")
        tap("Check code")
        assertEquals(listOf("send +48 123456789", "code 123456"), events)
    }

    @Test
    fun otherWaysAndDocuments_areOpened() {
        show()
        for (text in listOf("Continue with Facebook", "Continue with Google")) tap(text)
        assertEquals(listOf("facebook", "google"), events)
        for ((title, text) in mapOf("Terms and conditions" to "By downloading or using the app", "Privacy policy" to "The newest version is always in the app")) {
            tap(title)
            compose.onNodeWithText(text, substring = true).assertExists()
            compose.onNodeWithText("OK").performClick()
        }
    }

    @Test
    fun duringSigningIn_nothingElseCanBeChosen() {
        inProgress = SignInMethod.GOOGLE
        show(SignInMethod.EMAIL)
        for (text in listOf("Continue with email", "Continue with Facebook", "Continue with Google", "Continue with phone", "Create an account")) {
            compose.onNodeWithText(text).assertIsNotEnabled()
        }
    }

    @Test
    fun logo_isShownWhileCheckingTheProfile() {
        compose.setContent { PinderTheme { SplashScreen() } }
        compose.onNodeWithContentDescription("Pinder").assertIsDisplayed()
    }

    private fun tap(text: String) = compose.onNodeWithText(text).performScrollTo().performClick()

    private fun show(openForm: SignInMethod? = null) = compose.setContent {
        PinderTheme {
            LoginScreen(inProgress, isCodeSent, openForm, LoginActions(
                    onEmail = { email, password -> events += "email $email $password" },
                    onForgottenPassword = { events += "reset $it" },
                    onRegister = { events += "register" },
                    onFacebook = { events += "facebook" },
                    onGoogle = { events += "google" },
                    onSendCode = { events += "send $it" },
                    onCode = { events += "code $it" }))
        }
    }
}
