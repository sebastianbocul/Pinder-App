package com.pinder.app.notifications

import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.graphics.Bitmap
import androidx.core.app.NotificationCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.RequestBuilder
import com.bumptech.glide.RequestManager
import com.bumptech.glide.request.target.CustomTarget
import com.google.firebase.messaging.RemoteMessage
import com.pinder.app.AndroidVersion
import com.pinder.app.BaseApplication
import com.pinder.app.FakeFirebase
import com.pinder.app.FakePreferences
import com.pinder.app.PartialMock
import com.pinder.app.anything
import com.pinder.app.chat.ChatActivity
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyInt
import org.mockito.ArgumentMatchers.anyString
import org.mockito.ArgumentMatchers.eq
import org.mockito.MockedStatic
import org.mockito.Mockito.RETURNS_SELF
import org.mockito.Mockito.doAnswer
import org.mockito.Mockito.mock
import org.mockito.Mockito.mockConstruction
import org.mockito.Mockito.mockStatic
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when` as whenever
import org.mockito.Mockito.withSettings

/**
 * A message from another user, on phones before and since Android 8, which have separate code.
 */
class NotificationsTest {
    private val SENDER = "aB1cD2"
    private lateinit var firebase: FakeFirebase
    private val phone = FakePreferences()
    private val manager = mock(NotificationManager::class.java)
    private val context = mutableMapOf<String, Any?>()
    private val data = mutableMapOf<String, String>()
    private val openedWith = mutableMapOf<String, Any?>()
    private val openedScreens = mutableListOf<Any?>()
    private val titles = mutableListOf<Any?>()
    private val mocks = mutableListOf<AutoCloseable>()
    private var loadedPicture: String? = null

    @BeforeEach
    fun setup() {
        firebase = FakeFirebase("me")
        BaseApplication.inForeground = false
        data["sent"] = "me"
        data["user"] = SENDER
        data["title"] = "Adam"
        data["body"] = "Hi"
        data["profileImageUrl"] = "default"

        val application = mock(Application::class.java)
        whenever(application.resources).thenReturn(mock(Resources::class.java))
        context["getApplicationContext"] = application
        context["getApplication"] = application
        context["getSystemService"] = manager
        context["getSharedPreferences"] = phone.preferences

        mocks.add(mockConstruction(Intent::class.java) { intent, call ->
            openedScreens.add(call.arguments()[1])
            doAnswer { openedWith.put(it.getArgument(0), it.getArgument(1)) }.`when`(intent).putExtra(anyString(), anyString())
        })
        mocks.add(mockStatic(PendingIntent::class.java))
        mocks.add(mockConstruction(Notification.Builder::class.java, withSettings().defaultAnswer(RETURNS_SELF)) { builder, _ ->
            doAnswer {
                titles.add(it.getArgument(0))
                builder
            }.`when`(builder).setContentTitle(any())
        })
        mocks.add(mockConstruction(NotificationCompat.Builder::class.java, withSettings().defaultAnswer(RETURNS_SELF)) { builder, _ ->
            doAnswer {
                titles.add(it.getArgument(0))
                builder
            }.`when`(builder).setContentTitle(any())
        })
        val glide: MockedStatic<Glide> = mockStatic(Glide::class.java)
        glide.`when`<Any> { Glide.with(any(Context::class.java)) }.thenAnswer { pictureLoader() }
        mocks.add(glide)
    }

    @AfterEach
    fun tearDown() {
        for (mock in mocks) mock.close()
        AndroidVersion.set(0)
        firebase.close()
    }

    @ParameterizedTest
    @ValueSource(ints = [24, 26, 36])
    fun message_isShown_andOpensTheChat(androidVersion: Int) {
        receive(androidVersion)

        verify(manager).notify(eq(SENDER.hashCode()), any())
        assertEquals(listOf("Adam"), titles)
        assertEquals(listOf(ChatActivity::class.java), openedScreens)
        assertEquals(mapOf("matchId" to SENDER, "matchName" to "Adam", "matchImageUrl" to "default", "fromActivity" to "notification"), openedWith)
    }

    @ParameterizedTest
    @ValueSource(ints = [24, 36])
    fun pictureOfTheSender_isLoadedFirst(androidVersion: Int) {
        data["profileImageUrl"] = "https://example.com/adam.jpg"
        receive(androidVersion)

        assertEquals("https://example.com/adam.jpg", loadedPicture)
        verify(manager).notify(eq(SENDER.hashCode()), any())
    }

    @ParameterizedTest
    @ValueSource(ints = [24, 36])
    fun openApp_showsNoNotifications(androidVersion: Int) {
        BaseApplication.inForeground = true
        receive(androidVersion)
        nothingIsShown()
    }

    @ParameterizedTest
    @ValueSource(ints = [24, 36])
    fun messageForAnotherAccount_isNotShown(androidVersion: Int) {
        data["sent"] = "ewa"
        receive(androidVersion)
        nothingIsShown()
    }

    @Test
    fun afterSigningOut_nothingIsShown() {
        firebase.auth.signOut()
        receive(36)
        nothingIsShown()
    }

    @Test
    fun myOwnMessage_isNotShown() {
        phone.values["CURRENT_USERID"] = SENDER
        receive(36)
        nothingIsShown()
    }

    @Test
    fun newerPhones_needAChannel() {
        receive(36)
        verify(manager).createNotificationChannel(any())
    }

    @Test
    fun android8_needsAChannelToo() {
        receive(26)
        verify(manager).createNotificationChannel(any())
    }

    @ParameterizedTest
    @ValueSource(strings = ["abcdef", "a99999999999"])
    fun anySenderId_isAccepted(sender: String) {
        data["user"] = sender
        receive(36)
        verify(manager).notify(anyInt(), any())
    }

    private fun receive(androidVersion: Int) {
        AndroidVersion.set(androidVersion)
        val message = mock(RemoteMessage::class.java)
        whenever(message.data).thenReturn(data)
        // The service creates this object itself, so its Android methods have to be replaced on the way
        val newer = if (androidVersion < 26) null else PartialMock.create(OreoAndAboveNotification::class.java, context, mock(Context::class.java))
        mockConstruction(OreoAndAboveNotification::class.java) { created, _ ->
            doAnswer { newer?.sendOAndAboveNotification(it.getArgument(0)) }.`when`(created).sendOAndAboveNotification(anything())
        }.use {
            PartialMock.create(FirebaseMessaging::class.java, context).onMessageReceived(message)
        }
    }

    private fun nothingIsShown() {
        verify(manager, never()).notify(anyInt(), any())
    }

    @Suppress("UNCHECKED_CAST")
    private fun pictureLoader(): RequestManager {
        val request = mock(RequestBuilder::class.java) as RequestBuilder<Bitmap>
        whenever(request.load(anyString())).thenAnswer {
            loadedPicture = it.getArgument(0)
            request
        }
        whenever(request.into(any<CustomTarget<Bitmap>>())).thenAnswer {
            it.getArgument<CustomTarget<Bitmap>>(0).onResourceReady(mock(Bitmap::class.java), null)
            it.getArgument<CustomTarget<Bitmap>>(0)
        }
        val manager = mock(RequestManager::class.java)
        whenever(manager.asBitmap()).thenReturn(request)
        return manager
    }
}
