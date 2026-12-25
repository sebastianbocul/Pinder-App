package com.pinder.app.settings

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.GetTokenResult
import com.google.firebase.auth.UserInfo
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.ListResult
import com.google.firebase.storage.StorageReference
import com.pinder.app.FakeFirebase
import com.pinder.app.anything
import com.pinder.app.common.Resource
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when` as whenever

class FirebaseAccountRepositoryTest {
    private val firebase = FakeFirebase("me")
    private val image = mock(StorageReference::class.java)
    private val storage = mock(FirebaseStorage::class.java)
    private val account = FirebaseAccountRepository(firebase.auth, firebase.database, storage)

    @BeforeEach
    fun setup() {
        firebase.set("Users/me/dateOfBirth", "14/05/1997")
        firebase.set("Users/me/tags/bike/gender", "Any")
        firebase.set("Tags/bike/me", true)

        whenever(image.child(anyString())).thenReturn(image)
        whenever(image.delete()).thenAnswer { FakeFirebase.done(null) }
        val images = mock(ListResult::class.java)
        whenever(images.items).thenReturn(listOf(image))
        whenever(image.listAll()).thenAnswer { FakeFirebase.done(images) }
        whenever(storage.reference).thenReturn(image)
    }

    @AfterEach
    fun tearDown() {
        firebase.close()
    }

    @Test
    fun deletedAccount_leavesNothingBehind() {
        firebase.set("Users/me/connections/matches/adam/ChatId", "chat1")
        firebase.set("Users/adam/connections/matches/me/ChatId", "chat1")
        firebase.set("Users/adam/name", "Adam")
        firebase.set("Chat/chat1/m1/text", "Hi")
        signedInSecondsAgo(10)
        whenever(firebase.user.delete()).thenAnswer { FakeFirebase.done(null) }
        account.delete(null)

        assertEquals(Resource.Status.SUCCESS, account.deletion.value!!.status)
        assertEquals(true, account.deletion.value!!.data)
        assertEquals(mapOf("Users" to mapOf("adam" to mapOf("name" to "Adam"))), firebase.get(""))
        verify(image).delete()
        verify(firebase.user).delete()
    }

    @Test
    fun afterAnOldSignIn_theAccountIsNotTouched() {
        signedInSecondsAgo(3600)
        account.delete(null)

        assertEquals(Resource.Status.ERROR, account.deletion.value!!.status)
        assertEquals("Due to safety reasons please re-login and try again", account.deletion.value!!.message)
        assertTrue(firebase.exists("Users/me"))
        account.closeDeletionError()
        assertNull(account.deletion.value)
        verify(image, never()).delete()
        verify(firebase.user, never()).delete()
    }

    @Test
    fun password_isEnoughAlsoAfterAnOldSignIn() {
        signedInSecondsAgo(3600)
        withPassword(FakeFirebase.done(null))
        whenever(firebase.user.delete()).thenAnswer { FakeFirebase.done(null) }
        assertTrue(account.hasPassword)
        account.delete("secret")

        assertEquals(Resource.Status.SUCCESS, account.deletion.value!!.status)
        assertFalse(firebase.exists("Users/me"))
        verify(firebase.user).delete()
    }

    @Test
    fun wrongPassword_deletesNothing() {
        withPassword(FakeFirebase.failed(mock(FirebaseAuthInvalidCredentialsException::class.java)))
        account.delete("something else")

        assertEquals("Wrong password", account.deletion.value!!.message)
        assertTrue(firebase.exists("Users/me"))
        verify(image, never()).delete()
        verify(firebase.user, never()).delete()
    }

    @Test
    fun accountFromGoogle_hasNoPassword() {
        val google = mock(UserInfo::class.java)
        whenever(google.providerId).thenReturn("google.com")
        whenever(firebase.user.providerData).thenReturn(listOf(google))
        assertFalse(account.hasPassword)
    }

    @Test
    fun whenDataCannotBeDeleted_theAccountStays() {
        signedInSecondsAgo(10)
        firebase.denyWriting()
        account.delete(null)

        assertEquals("Account could not be deleted. Check your internet connection and try again", account.deletion.value!!.message)
        verify(firebase.user, never()).delete()
    }

    @Test
    fun signOut_endsTheSession_andNotificationsOnThisPhone() {
        firebase.set("Tokens/me/token", "token1")
        account.signOut()
        assertFalse(firebase.exists("Tokens/me"))
        assertNull(firebase.auth.currentUser)
        assertTrue(firebase.exists("Users/me"))
    }

    @Test
    fun deletingAccount_removesEverythingAboutTheUser() {
        val updates: Map<String, Any?> = FirebaseAccountRepository.deletionUpdates("me",
                listOf("default", "bike"), mapOf("adam" to "chat1"))

        assertEquals(setOf(
                "Users/me", "Geofire/me", "Tokens/me", "LastRead/me", "Tags/default/me", "Tags/bike/me",
                "Users/adam/connections/matches/me", "Users/adam/connections/yes/me", "Chat/chat1", "ChatMembers/chat1"), updates.keys)
        assertEquals(setOf(null), updates.values.toSet())
    }

    @Test
    fun deletingAccount_withBrokenMatch_neverTouchesAllChats() {
        val chatIds = mutableMapOf<String, String?>()
        chatIds["adam"] = null

        assertTrue(FirebaseAccountRepository.deletionUpdates("me", emptyList(), chatIds).keys
                .none { path -> path.startsWith("Chat") })
    }

    @Test
    fun signIn_isRecentForFourMinutes() {
        assertTrue(FirebaseAccountRepository.isSignInRecent(1000, 1000))
        assertTrue(FirebaseAccountRepository.isSignInRecent(1000, 1239))
        assertFalse(FirebaseAccountRepository.isSignInRecent(1000, 1240))
    }

    private fun withPassword(answer: Task<Void>) {
        val email = mock(UserInfo::class.java)
        whenever(email.providerId).thenReturn("password")
        whenever(firebase.user.providerData).thenReturn(listOf(email))
        whenever(firebase.user.email).thenReturn("me@example.com")
        whenever(firebase.user.reauthenticate(anything())).thenReturn(answer)
    }

    private fun signedInSecondsAgo(seconds: Long) {
        val token = mock(GetTokenResult::class.java)
        whenever(token.authTimestamp).thenReturn(100000 - seconds)
        whenever(token.issuedAtTimestamp).thenReturn(100000L)
        whenever(firebase.user.getIdToken(true)).thenAnswer { FakeFirebase.done(token) }
    }
}
