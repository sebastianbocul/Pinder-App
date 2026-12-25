package com.pinder.app.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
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
class RegistrationScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private var isSending by mutableStateOf(false)
    private var error by mutableStateOf<String?>(null)
    private val registered = mutableListOf<Any?>()

    @Test
    fun withEmail_accountAndProfileAreCreated() {
        show(withEmail = true)
        compose.onNodeWithText("Name").performTextInput("Ania ")
        chooseBirthDate()
        choose("I am", "Female")
        choose("Looking for", "Male")
        compose.onNodeWithText("Email").performTextInput("ania@example.com")
        compose.onNodeWithText("Password").performTextInput("secret")
        tap("Register")
        compose.onNodeWithText("Fill all fields").assertExists()
        assertEquals(emptyList<Any>(), registered)

        compose.onNodeWithText("Repeat password").performTextInput("secret")
        tap("Register")
        assertEquals(listOf(NewUser("Ania", "Female", "Male", "14/05/1997"), NewAccount("ania@example.com", "secret")), registered)
        compose.onNodeWithText("Fill all fields").assertDoesNotExist()
    }

    @Test
    fun afterSigningInWithGoogle_onlyTheProfileIsMissing() {
        show(withEmail = false, name = "Adam")
        compose.onNodeWithText("Email").assertDoesNotExist()
        choose("I am", "Male")
        chooseBirthDate()
        tap("Register")
        compose.onNodeWithText("Fill all fields").assertExists()

        choose("Looking for", "Any")
        tap("Register")
        assertEquals(listOf(NewUser("Adam", "Male", "Any", "14/05/1997"), null), registered)
    }

    @Test
    fun errorFromTheServer_isShown_andTheButtonWaits() {
        error = "No internet connection"
        isSending = true
        show(withEmail = true)
        compose.onNodeWithText("No internet connection").assertExists()
        compose.onNodeWithText("Register").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Back").performClick()
        assertEquals(listOf("back"), registered)
    }

    private fun tap(text: String) = compose.onNodeWithText(text).performScrollTo().performClick()

    private fun choose(label: String, option: String) =
            compose.onNode(hasText(option) and hasAnyAncestor(hasTestTag(label))).performScrollTo().performClick().assertIsSelected()

    private fun chooseBirthDate() {
        compose.onNodeWithText("Date of birth").performClick()
        compose.onNode(hasSetTextAction() and hasAnyAncestor(isDialog())).performTextInput("05141997")
        compose.onNodeWithText("Save").performClick()
        compose.onNodeWithText("14/05/1997").assertExists()
    }

    private fun show(withEmail: Boolean, name: String = "") = compose.setContent {
        PinderTheme { RegistrationScreen(withEmail, name, isSending, error, { user, account -> registered.addAll(listOf(user, account)) }, { registered.add("back") }) }
    }
}
