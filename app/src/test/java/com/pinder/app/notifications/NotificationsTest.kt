package com.pinder.app.notifications

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.graphics.Bitmap
import com.pinder.app.BaseApplication
import com.pinder.app.main.MainActivity
import com.pinder.app.main.Route
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

/** A message or a match, which comes when the app is closed. */
@RunWith(RobolectricTestRunner::class)
class NotificationsTest {
    private val context: Application = RuntimeEnvironment.getApplication()
    private val manager = context.getSystemService(NotificationManager::class.java)
    private val pictures = mutableListOf<String>()
    private var picture: Bitmap? = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    private val notifications = Notifications(context) {
        pictures += it
        picture
    }
    private val message = mapOf("sent" to "me", "user" to "aB1cD2", "title" to "Adam", "body" to "Hi", "profileImageUrl" to "https://example.com/adam.jpg")

    @Before
    fun setup() {
        BaseApplication.inForeground = false
        shadowOf(context).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        shadowOf(manager).setNotificationsEnabled(true)
    }

    @After
    fun tearDown() {
        BaseApplication.inForeground = false
    }

    @Test
    fun message_showsWhoWroteAndWhat() {
        val shown = receive(message)!!
        assertEquals("Adam", shown.title)
        assertEquals("Hi", shown.text)
        assertEquals(listOf("https://example.com/adam.jpg"), pictures)
        assertNotNull(shown.getLargeIcon())
    }

    @Test
    fun match_hasATextFromTheApp() {
        assertEquals("You like each other. Say hi!", receive(message - "body")!!.text)
    }

    @Test
    fun tap_opensTheChat() {
        val intent = shadowOf(receive(message)!!.contentIntent).savedIntent
        assertEquals(MainActivity::class.java.name, intent.component?.className)
        assertEquals(Route.Chat("aB1cD2", "Adam", "https://example.com/adam.jpg"), Route.Chat.from(intent))
    }

    @Test
    fun withoutAPhoto_nothingIsLoaded() {
        assertNull(receive(message + ("profileImageUrl" to "default"))!!.getLargeIcon())
        assertTrue(pictures.isEmpty())
    }

    @Test
    fun photoWhichCannotBeLoaded_doesNotHideTheMessage() {
        picture = null
        assertEquals("Hi", receive(message)!!.text)
    }

    @Test
    fun somebodyWithoutAName_isNotAnEmptyTitle() {
        assertEquals("Pinder", receive(message + ("title" to ""))!!.title)
    }

    @Test
    fun eachPerson_hasOneNotification() {
        receive(message)
        receive(message + ("body" to "Are you there?"))
        receive(message + mapOf("user" to "a99999999999", "title" to "Ewa"))
        assertEquals(2, shadowOf(manager).size())
    }

    @Test
    fun channel_hasANameForTheSettingsOfThePhone() {
        receive(message)
        assertEquals(listOf("Messages and matches"), manager.notificationChannels.map { it.name })
    }

    @Test
    fun openApp_showsNoNotifications() {
        BaseApplication.inForeground = true
        assertNull(receive(message))
    }

    @Test
    fun messageForAnotherAccount_isNotShown() {
        assertNull(receive(message + ("sent" to "ewa")))
        assertNull(receive(message, myId = null))
    }

    @Test
    fun myOwnOrUnsignedMessage_isNotShown() {
        assertNull(receive(message + ("user" to "me")))
        assertNull(receive(message - "user"))
    }

    @Test
    fun turnedOffNotifications_areNotShown() {
        shadowOf(manager).setNotificationsEnabled(false)
        assertNull(receive(message))
        assertTrue(pictures.isEmpty())
    }

    /** @return the newest notification */
    private fun receive(data: Map<String, String>, myId: String? = "me"): Notification? {
        notifications.received(data, myId)
        return shadowOf(manager).allNotifications.lastOrNull()
    }

    private val Notification.title get() = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
    private val Notification.text get() = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
}
