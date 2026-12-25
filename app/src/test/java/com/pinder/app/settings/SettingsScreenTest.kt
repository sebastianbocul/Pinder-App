package com.pinder.app.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.pinder.app.common.Resource
import com.pinder.app.ui.PinderTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private var state by mutableStateOf<AccountSettings?>(AccountSettings("14/05/1997", showMyLocation = true, sortByDistance = false))
    private var accountDeletion by mutableStateOf<Resource<Boolean>?>(null)
    private var appearance by mutableStateOf(Appearance.PHONE)
    private var areNotificationsOn by mutableStateOf(true)
    private var hasPassword = false
    private val events = mutableListOf<String>()

    @Test
    fun switches_showAndChangeTheSettings() {
        show()
        compose.onNodeWithText("Show me on the map").assertIsOn().performClick().assertIsOff()
        compose.onNodeWithText("Nearest people first").assertIsOff().performClick().assertIsOn()
        assertEquals(listOf("location false", "sort true"), events)
    }

    @Test
    fun notifications_showWhetherTheyAreOn() {
        areNotificationsOn = false
        show()
        compose.onNodeWithText("Off").assertExists()
        tap("Notifications")
        areNotificationsOn = true
        compose.onNodeWithText("On").assertExists()
        assertEquals(listOf("notifications"), events)
    }

    @Test
    fun appearance_isChosenInAWindow() {
        show()
        tap("Same as the phone")
        compose.onNode(hasText("Same as the phone") and isSelectable()).assertIsSelected()
        compose.onNodeWithText("Dark").assertIsNotSelected().performClick()
        compose.onNodeWithText("Light").assertDoesNotExist()
        compose.onNodeWithText("Dark").assertExists()
        assertEquals(listOf("appearance DARK"), events)
    }

    @Test
    fun appearance_staysAsItWas_whenTheSameIsChosenOrTheWindowIsClosed() {
        appearance = Appearance.LIGHT
        show()
        tap("Appearance")
        compose.onNode(hasText("Light") and isSelectable()).performClick()
        tap("Appearance")
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithText("Dark").assertDoesNotExist()
        assertEquals(emptyList<String>(), events)
    }

    @Test
    fun birthDate_canBeWritten() {
        show()
        writeDate("02011990")
        compose.onNodeWithText("Save").assertIsEnabled().performClick()
        // The order of a day and a month in the window depends on the language of the phone, here American
        assertEquals(listOf("date 01/02/1990"), events)
    }

    @Test
    fun child_cannotSaveTheirBirthDate() {
        show()
        writeDate("01012020")
        compose.onNodeWithText("Save").assertIsNotEnabled()
        compose.onNodeWithText("Cancel").performClick()
        assertEquals(emptyList<String>(), events)
    }

    @Test
    fun unchangedDate_isNotSaved() {
        show()
        compose.onNodeWithText("14/05/1997").performClick()
        compose.onNodeWithText("Save").performClick()
        assertEquals(emptyList<String>(), events)
    }

    @Test
    fun unfinishedDateFromAnOldVersion_canBeReplaced() {
        state = state!!.copy(birthDate = "01/0M/YYYY")
        show()
        compose.onNodeWithText("01/0M/YYYY").performClick()
        compose.onNodeWithText("Save").assertIsNotEnabled()
    }

    @Test
    fun documentsAndSigningOut_workAlsoBeforeLoading() {
        state = null
        show()
        for ((item, text) in mapOf("Privacy policy" to "The newest version is always in the app", "Terms and conditions" to "By downloading or using the app", "Licences" to "Coil")) {
            tap(item)
            compose.onNodeWithText(text, substring = true).assertExists()
            compose.onNodeWithText("OK").performClick()
            compose.onNodeWithText(text, substring = true).assertDoesNotExist()
        }
        tap("Sign out")
        assertEquals(listOf("sign out"), events)
        compose.onNodeWithText("Date of birth").assertDoesNotExist()
    }

    @Test
    fun report_isSentWhenItHasAnyText() {
        show()
        tap("Report a bug or an idea")
        compose.onNodeWithText("Send").assertIsNotEnabled()
        compose.onNodeWithText("What should be better?").performTextInput("The colours")
        compose.onNodeWithText("Send").performClick()
        compose.onNodeWithText("Send").assertDoesNotExist()
        assertEquals(listOf("report The colours"), events)
    }

    @Test
    fun blockedPeople_canBeOpened() {
        show()
        tap("Blocked people")
        assertEquals(listOf("blocked"), events)
    }

    @Test
    fun account_isDeletedAfterConfirmation() {
        show()
        tap("Delete account")
        compose.onNodeWithText("Cancel").performClick()
        assertEquals(emptyList<String>(), events)

        tap("Delete account")
        compose.onNodeWithText("Delete").performClick()
        assertEquals(listOf("delete null"), events)
        accountDeletion = Resource.loading(null)
        compose.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()
    }

    @Test
    fun accountWithAPassword_isDeletedAfterWritingIt() {
        hasPassword = true
        show()
        tap("Delete account")
        compose.onNodeWithText("Delete").assertIsNotEnabled()
        compose.onNodeWithText("Your password").performTextInput("secret")
        compose.onNodeWithText("Delete").performClick()
        assertEquals(listOf("delete secret"), events)
    }

    @Test
    fun reasonWhyTheAccountWasNotDeleted_isShownUntilItIsClosed() {
        accountDeletion = Resource.error("Sign in again", null)
        show()
        compose.onNodeWithText("Sign in again").assertIsDisplayed()
        compose.onNodeWithText("OK").performClick()
        compose.onNodeWithText("Sign in again").assertDoesNotExist()
    }

    @Test
    fun testingButtons_areOnlyInTheDebugVersion() {
        show(isDebug = true)
        tap("Restart matches")
        tap("Move locations to GeoFire")
        assertEquals(listOf("restart", "move"), events)
    }

    @Test
    fun releaseVersion_hasNoTestingButtons() {
        show()
        compose.onNodeWithText("Restart matches").assertDoesNotExist()
        compose.onNodeWithText("Pinder 1.7").assertExists()
    }

    private fun writeDate(date: String) {
        compose.onNodeWithText("Date of birth").performClick()
        compose.onNode(hasSetTextAction()).performTextReplacement(date)
    }

    private fun tap(item: String) = compose.onNodeWithText(item).performScrollTo().performClick()

    private fun show(isDebug: Boolean = false) = compose.setContent {
        PinderTheme {
            SettingsScreen(SettingsUiState(state, appearance = appearance, accountDeletion = accountDeletion, hasPassword = hasPassword), "1.7", isDebug, SettingsActions(
                    onBirthDate = { events += "date $it" },
                    onShowMyLocation = {
                        events += "location $it"
                        state = state!!.copy(showMyLocation = it)
                    },
                    onSortByDistance = {
                        events += "sort $it"
                        state = state!!.copy(sortByDistance = it)
                    },
                    onAppearance = {
                        events += "appearance $it"
                        appearance = it
                    },
                    onNotifications = { events += "notifications" },
                    onOpenBlocked = { events += "blocked" },
                    onReport = { events += "report $it" },
                    onSignOut = { events += "sign out" },
                    onDeleteAccount = { events += "delete $it" },
                    onCloseDeletionError = { accountDeletion = null },
                    onRestartMatches = { events += "restart" },
                    onMoveLocations = { events += "move" }), onBack = { events += "back" }, areNotificationsOn = areNotificationsOn)
        }
    }
}
