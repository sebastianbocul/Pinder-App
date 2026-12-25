package com.pinder.app.login

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.google.firebase.auth.FirebaseAuth
import com.pinder.app.DeviceTest
import com.pinder.app.LocalFirebase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class LoginTest : DeviceTest() {
    private val me get() = FirebaseAuth.getInstance().currentUser

    @Test
    fun email_opensTheApp_andSigningOutComesBack() {
        open()
        see("Sign in").assertIsNotEnabled()
        write("Email", myEmail)
        write("Password", password)
        tap("Sign in")
        see("Discover")
        assertEquals(myId, me?.uid)

        openTab("Profile")
        tap("Settings")
        see("Sign out").performScrollTo()
        tap("Sign out")
        see("Continue with email")
        assertNull(me)
    }

    @Test
    fun wrongPassword_canBeCorrected() {
        open()
        write("Email", myEmail)
        write("Password", "something else")
        tap("Sign in")
        waitUntil("the form is ready again") { runCatching { see("Sign in").assertIsEnabled() }.isSuccess }
        assertNull(me)

        see(hasText("Password") and hasSetTextAction()).performTextReplacement(password)
        tap("Sign in")
        see("Discover")
    }

    @Test
    fun forgottenPassword_sendsALink() {
        open()
        see("Forgot your password?").assertIsNotEnabled()
        write("Email", myEmail)
        tap("Forgot your password?")
        waitUntil("the link is sent") { LocalFirebase.passwordResets().contains(myEmail) }
    }

    @Test
    fun signedInBefore_goesStraightToTheApp() {
        openApp().close()
        open()
        see("Discover")
    }

    @Test
    fun newAccount_isCheckedAndSaved() {
        val email = "${LocalFirebase.PREFIX}new-${System.currentTimeMillis()}@example.com"
        open()
        tap("Create an account")
        write("Name", "Nowa")
        tapLower("Register")
        see("Fill all fields")

        tapLower("Date of birth")
        see(hasSetTextAction() and hasAnyAncestor(isDialog())).performTextInput("05141997")
        tapInDialog("Save")
        see("14/05/1997")
        choose("I am", "Female")
        choose("Looking for", "Any")
        writeLower("Email", email)
        writeLower("Password", password)
        writeLower("Repeat password", "a different one")
        tapLower("Register")
        see("Passwords do not match")
        assertNull(LocalFirebase.findAccount(email))

        see(hasText("Repeat password") and hasSetTextAction()).performScrollTo().performTextReplacement(password)
        tapLower("Register")
        see("Add your photo")
        tapLower("Not now")
        see("Discover")
        val id = LocalFirebase.findAccount(email)
        assertNotNull(id)
        waitForData("Users/$id/name", "Nowa")
        waitForData("Users/$id/sex", "Female")
        waitForData("Users/$id/dateOfBirth", "14/05/1997")
        waitForData("Users/$id/tags/default/gender", "Any")
        waitForData("Tags/default/$id", true)
    }

    private fun open() {
        launch()
    }

    private fun choose(label: String, option: String) {
        val chip = hasText(option) and hasAnyAncestor(hasTestTag(label))
        see(chip).performScrollTo()
        tap(chip)
    }

    private fun tapLower(text: String) {
        see(text).performScrollTo()
        tap(text)
    }

    private fun writeLower(field: String, text: String) {
        see(hasText(field) and hasSetTextAction()).performScrollTo()
        write(field, text)
    }
}
