package com.pinder.app.notifications

import android.app.Notification
import android.app.NotificationManager
import androidx.test.platform.app.InstrumentationRegistry
import com.pinder.app.BaseApplication
import com.pinder.app.DeviceTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test

/** What happens after the server sends something. Sending needs the real Firebase, so it is not tested here. */
class NotificationsTest : DeviceTest() {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val manager = context.getSystemService(NotificationManager::class.java)

    @After
    fun removeNotifications() {
        BaseApplication.inForeground = false
        manager.cancelAll()
    }

    @Test
    fun message_isShown_andOpensTheChat() {
        allowNotifications()
        val adam = addMatch("Adam", messages = arrayOf(false to "Coffee on Saturday?"))
        openApp()
        // The app is open in this test, but the notification comes as if it was closed
        BaseApplication.inForeground = false
        Notifications(context).received(mapOf("sent" to myId, "user" to adam, "title" to "Adam", "body" to "Coffee on Saturday?", "profileImageUrl" to "default"), myId)

        waitUntil("the notification is shown") { manager.activeNotifications.any { it.id == adam.hashCode() } }
        val shown = manager.activeNotifications.first { it.id == adam.hashCode() }.notification
        assertEquals("Adam", shown.extras.getString(Notification.EXTRA_TITLE))
        shown.contentIntent.send()
        see("Coffee on Saturday?")
        see("Message")
    }

    private fun allowNotifications() {
        InstrumentationRegistry.getInstrumentation().uiAutomation.grantRuntimePermission(context.packageName, "android.permission.POST_NOTIFICATIONS")
        assumeTrue(manager.areNotificationsEnabled())
    }
}
