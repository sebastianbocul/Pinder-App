package com.pinder.app.notifications

import com.google.firebase.messaging.FirebaseMessaging
import com.pinder.app.FakeFirebase
import com.pinder.app.FakePreferences
import com.pinder.app.common.SharedPreferencesHelper
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when` as whenever

class FirebaseNotificationsRepositoryTest {
    private val firebase = FakeFirebase("me")
    private val phone = FakePreferences()
    private val messaging = mock(FirebaseMessaging::class.java)
    private val notifications =
            FirebaseNotificationsRepository(phone.context, firebase.auth, firebase.database, messaging)

    @AfterEach
    fun tearDown() {
        firebase.close()
    }

    @Test
    fun token_isSavedForTheSignedInUser() {
        whenever(messaging.token).thenAnswer { FakeFirebase.done("token1") }
        notifications.register()

        assertEquals("token1", firebase.get("Tokens/me/token"))
        assertEquals("me", SharedPreferencesHelper.getCurrentUserID(phone.context))
    }

    @Test
    fun withoutAUserOrAToken_nothingIsSaved() {
        whenever(messaging.token).thenAnswer { FakeFirebase.failed<Any>(Exception()) }
        notifications.register()
        firebase.auth.signOut()
        notifications.register()
        assertNull(firebase.get("Tokens"))
    }
}
