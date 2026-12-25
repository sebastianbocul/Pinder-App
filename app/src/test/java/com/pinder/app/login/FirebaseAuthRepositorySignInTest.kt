package com.pinder.app.login

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.pinder.app.FakeFirebase
import com.pinder.app.common.Resource
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when` as whenever

class FirebaseAuthRepositorySignInTest {
    private val ANIA = NewUser("Ania", "Female", "Male", "14/05/1997")
    private val firebase = FakeFirebase("me")
    private val credential = mock(AuthCredential::class.java)
    private val auth = FirebaseAuthRepository(firebase.auth, firebase.database)

    @AfterEach
    fun tearDown() {
        firebase.close()
    }

    @Test
    fun signIn_tellsWhetherThereIsAProfile() {
        whenever(firebase.auth.signInWithCredential(credential)).thenAnswer { FakeFirebase.done(mock(AuthResult::class.java)) }

        auth.signIn(credential)
        check(auth.signInResult.value!!.getContentIfNotHandled(), Resource.Status.SUCCESS, false, null)

        firebase.set("Users/me/name", "Ania")
        auth.signIn(credential)
        check(auth.signInResult.value!!.getContentIfNotHandled(), Resource.Status.SUCCESS, true, null)
    }

    @Test
    fun failedSignIn_isReported() {
        whenever(firebase.auth.signInWithCredential(credential)).thenAnswer { FakeFirebase.failed<Any>(Exception()) }
        auth.signIn(credential)
        check(auth.signInResult.value!!.getContentIfNotHandled(), Resource.Status.ERROR, null, "Authentication failed.")
    }

    @Test
    fun profileThatCannotBeRead_isReported_andCanBeCheckedAgain() {
        firebase.denyReading("Users/me")
        auth.checkProfile()
        check(auth.signInResult.value!!.getContentIfNotHandled(), Resource.Status.ERROR, null, "Something went wrong. Please try again")
        auth.checkProfile()
        assertEquals(Resource.Status.ERROR, auth.signInResult.value!!.getContentIfNotHandled()!!.status)
    }

    @Test
    fun forgottenPassword_doesNotTellWhoHasAnAccount() {
        assertEquals(PasswordReset.SENT, resetPassword(null))
        assertEquals(PasswordReset.SENT, resetPassword(FirebaseAuthInvalidUserException("ERROR_USER_NOT_FOUND", "No user")))
        assertEquals(PasswordReset.WRONG_EMAIL, resetPassword(FirebaseAuthInvalidCredentialsException("ERROR_INVALID_EMAIL", "Broken")))
        assertEquals(PasswordReset.FAILED, resetPassword(FirebaseNetworkException("offline")))
    }

    private fun resetPassword(error: Exception?): PasswordReset {
        whenever(firebase.auth.sendPasswordResetEmail("ania@example.com")).thenAnswer {
            error?.let { FakeFirebase.failed<Any>(it) } ?: FakeFirebase.done<Any>(null)
        }
        return runBlocking { auth.resetPassword("ania@example.com") }
    }

    @Test
    fun startOfTheApp_checksTheProfile() {
        assertTrue(auth.isSignedIn())
        auth.checkProfile()
        check(auth.signInResult.value!!.getContentIfNotHandled(), Resource.Status.SUCCESS, false, null)
        firebase.set("Users/me/name", "Ania")
        auth.checkProfile()
        check(auth.signInResult.value!!.getContentIfNotHandled(), Resource.Status.SUCCESS, true, null)
    }

    @Test
    fun registration_createsTheAccountAndTheProfile() {
        whenever(firebase.auth.createUserWithEmailAndPassword("ania@example.com", "secret"))
                .thenAnswer { FakeFirebase.done(mock(AuthResult::class.java)) }
        auth.register("ania@example.com", "secret", ANIA)

        check(auth.registrationResult.value!!.getContentIfNotHandled(), Resource.Status.SUCCESS, true, null)
        assertEquals("Ania", firebase.get("Users/me/name"))
        assertEquals("default", firebase.get("Users/me/profileImageUrl"))
        assertEquals(true, firebase.get("Tags/default/me"))
    }

    @Test
    fun refusedAccount_leavesNoProfile() {
        whenever(firebase.auth.createUserWithEmailAndPassword("ania@example.com", "secret"))
                .thenAnswer { FakeFirebase.failed<Any>(FirebaseNetworkException("offline")) }
        auth.register("ania@example.com", "secret", ANIA)

        check(auth.registrationResult.value!!.getContentIfNotHandled(), Resource.Status.ERROR, null, "No internet connection")
        assertFalse(firebase.exists("Users/me"))
    }

    @Test
    fun profileThatCannotBeSaved_isReported() {
        firebase.denyWriting()
        auth.createProfile(ANIA)
        check(auth.registrationResult.value!!.getContentIfNotHandled(), Resource.Status.ERROR, null, "Registration failed. Please try again")
    }

    @Test
    fun profileWithoutAnAccount_isNotCreated() {
        firebase.auth.signOut()
        auth.createProfile(ANIA)

        assertEquals(Resource.Status.ERROR, auth.registrationResult.value!!.getContentIfNotHandled()!!.status)
        assertNull(firebase.get(""))
    }

    @Test
    fun cancelledRegistration_removesTheAccount() {
        auth.cancelRegistration()
        verify(firebase.user).delete()
        assertFalse(auth.isSignedIn())
    }

    private fun check(result: Resource<Boolean>?, status: Resource.Status, data: Boolean?, message: String?) {
        assertEquals(status, result!!.status)
        assertEquals(data, result!!.data)
        assertEquals(message, result!!.message)
    }
}
