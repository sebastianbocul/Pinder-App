package com.pinder.app.main

import android.content.Context
import android.net.ConnectivityManager
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.pinder.app.common.isOnline
import com.pinder.app.ui.PinderTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class OfflineMessageTest {
    @get:Rule
    val compose = createComposeRule()

    private var isOnline by mutableStateOf(true)

    @Test
    fun message_isShownAfterAWhileWithoutInternet_andDisappears() {
        show()
        compose.onNodeWithText(MESSAGE).assertDoesNotExist()
        isOnline = false
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(SHOWN_AFTER / 2)
        compose.onNodeWithText(MESSAGE).assertDoesNotExist()
        // With some time for the animation
        compose.mainClock.advanceTimeBy(SHOWN_AFTER * 2)
        compose.onNodeWithText(MESSAGE).assertIsDisplayed()
        compose.onNodeWithText("Matches").assertIsDisplayed()
        isOnline = true
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(SHOWN_AFTER)
        compose.onNodeWithText(MESSAGE).assertDoesNotExist()
    }

    @Test
    fun shortBreak_isNotShown() {
        show()
        isOnline = false
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(SHOWN_AFTER / 2)
        isOnline = true
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(SHOWN_AFTER * 2)
        compose.onNodeWithText(MESSAGE).assertDoesNotExist()
    }

    @Test
    fun changesOfTheNetwork_areFollowed_untilTheScreenIsClosed() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val connectivity = context.getSystemService(ConnectivityManager::class.java)
        val network = connectivity.activeNetwork!!
        val states = mutableListOf<Boolean>()
        runBlocking {
            val job = launch(Dispatchers.Unconfined) { context.isOnline().toList(states) }
            shadowOf(connectivity).networkCallbacks.toList().forEach { it.onLost(network) }
            shadowOf(connectivity).networkCallbacks.toList().forEach { it.onAvailable(network) }
            job.cancel()
            job.join()
        }
        assertEquals(listOf(true, false, true), states)
        assertEquals(0, shadowOf(connectivity).networkCallbacks.size)
    }

    private fun show() {
        compose.mainClock.autoAdvance = false
        compose.setContent { PinderTheme { WithOfflineMessage(isOnline) { Text("Matches") } } }
        compose.mainClock.advanceTimeByFrame()
    }

    private companion object {
        const val MESSAGE = "No internet connection"
    }
}
