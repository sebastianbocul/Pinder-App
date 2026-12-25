package com.pinder.app.ui.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pinder.app.ui.theme.PinderTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LocationPermissionScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun settings_areOfferedOnlyAfterARefusal() {
        var isDenied by mutableStateOf(false)
        val events = mutableListOf<String>()
        compose.setContent { PinderTheme { LocationPermissionScreen(isDenied, { events += "allow" }, { events += "settings" }) } }
        compose.onNodeWithText("Open settings").assertDoesNotExist()
        compose.onNodeWithText("Allow").performScrollTo().performClick()

        isDenied = true
        compose.onNodeWithText("Open settings").performScrollTo().performClick()
        assertEquals(listOf("allow", "settings"), events)
    }
}
