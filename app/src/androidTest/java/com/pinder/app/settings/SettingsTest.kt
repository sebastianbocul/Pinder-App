package com.pinder.app.settings

import android.content.res.Configuration
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import com.pinder.app.DeviceTest
import com.pinder.app.LocalFirebase
import com.pinder.app.common.SharedPreferencesHelper
import org.junit.After
import org.junit.Test

class SettingsTest : DeviceTest() {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val savedAppearance = Appearance.saved(instrumentation.targetContext)

    /** It belongs to the phone, not to the test user. */
    @After
    fun restoreAppearance() {
        SharedPreferencesHelper.setAppearance(instrumentation.targetContext, savedAppearance.name)
        instrumentation.runOnMainSync { savedAppearance.show(instrumentation.targetContext) }
    }

    @Test
    fun switchesAndBirthDate_areSaved() {
        openApp()
        openTab("Profile")
        tap("Settings")
        val nearest = hasText("Nearest people first") and isToggleable()
        see(nearest).assertIsOff()
        tap(nearest)
        see(nearest).assertIsOn()
        waitForData("Users/$myId/sortByDistance", true)

        tap(hasText("Date of birth") and hasText(BIRTH_DATE))
        see(hasSetTextAction() and hasAnyAncestor(isDialog())).performTextReplacement("02031990")
        tapInDialog("Save")
        see(hasText("Date of birth") and hasText("03/02/1990"))
        waitForData("Users/$myId/dateOfBirth", "03/02/1990")
    }

    @Test
    fun appearance_changesAtOnce() {
        openApp()
        openTab("Profile")
        tap("Settings")
        for ((name, night) in listOf("Dark" to Configuration.UI_MODE_NIGHT_YES, "Light" to Configuration.UI_MODE_NIGHT_NO)) {
            tap(hasText("Appearance"))
            tapInDialog(name)
            waitUntil("the app is $name") { nightMode() == night }
            see(hasText("Appearance") and hasText(name))
        }
    }

    @Test
    fun look_changesTheWholeApp_andIsRemembered() {
        val app = openApp()
        openTab("Profile")
        tap("Settings")
        tap(hasText("Look") and hasText("Closer"))
        see(hasScrollToNodeAction()).performScrollToNode(hasText("Bouquet") and isSelectable())
        tap(hasText("Bouquet") and isSelectable())
        see(hasText("Bouquet") and isSelectable()).assertIsSelected()
        app.recreate()
        see(hasText("Bouquet") and isSelectable()).assertIsSelected()
        tapIcon("Back")
        see(hasText("Look") and hasText("Bouquet"))
        tapIcon("Back")
        // Only the opened tab has its name written in this look
        see(hasText("Profile") and isSelectable())
        tap(hasContentDescription("Matches") and isSelectable())
        see(hasText("Matches") and isSelectable()).assertIsSelected()
    }

    @Test
    fun ideaIsSent_andDocumentsOpen() {
        openApp()
        openTab("Profile")
        tap("Settings")
        tap("Report a bug or an idea")
        write("What should be better?", "Only a test")
        tapInDialog("Send")
        waitUntil("the message is saved") { LocalFirebase.read("BugsAndImprovements").toString().contains(myId) }
        for (document in listOf("Privacy policy", "Terms and conditions", "Licences")) {
            see(document).performScrollTo()
            tap(document)
            see(hasText(document) and hasAnyAncestor(isDialog()))
            tapInDialog("OK")
            waitUntil("the window is closed") { runCatching { compose.onNode(isDialog()).assertDoesNotExist() }.isSuccess }
        }
    }

    private fun nightMode(): Int? {
        var mode: Int? = null
        instrumentation.runOnMainSync {
            mode = ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED).firstOrNull()
                    ?.resources?.configuration?.uiMode?.and(Configuration.UI_MODE_NIGHT_MASK)
        }
        return mode
    }
}
