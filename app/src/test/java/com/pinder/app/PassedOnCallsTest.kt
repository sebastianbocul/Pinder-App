package com.pinder.app

import com.google.firebase.auth.AuthCredential
import com.pinder.app.cards.Card
import com.pinder.app.cards.CardsRepository
import com.pinder.app.cards.CardsViewModel
import com.pinder.app.cards.LikesRepository
import com.pinder.app.login.AuthRepository
import com.pinder.app.login.AuthViewModel
import com.pinder.app.login.NewUser
import com.pinder.app.notifications.NotificationsRepository
import com.pinder.app.settings.AccountRepository
import com.pinder.app.settings.SettingsRepository
import com.pinder.app.settings.SettingsViewModel
import com.pinder.app.userprofile.UserProfileRepository
import com.pinder.app.userprofile.UserProfileViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when` as whenever

/**
 * Some methods of view models only pass the call on. These tests check that it reaches the right
 * method of the repository, with its arguments in the right order.
 */
@ExtendWith(MainDispatcherExtension::class)
class PassedOnCallsTest {
    @Test
    fun auth() {
        val repository = mock(AuthRepository::class.java)
        val viewModel = AuthViewModel(repository)
        val user = NewUser("Ania", "Female", "14/05/1997")
        val credential = mock(AuthCredential::class.java)

        whenever(repository.isSignedIn()).thenReturn(true)
        assertTrue(viewModel.isSignedIn())
        whenever(repository.getDisplayName()).thenReturn("Ania")
        assertEquals("Ania", viewModel.getDisplayName())
        viewModel.signIn(credential)
        verify(repository).signIn(credential)
        viewModel.checkProfile()
        verify(repository).checkProfile()
        viewModel.register("ania@example.com", "secret", user)
        verify(repository).register("ania@example.com", "secret", user)
        viewModel.createProfile(user)
        verify(repository).createProfile(user)
        viewModel.cancelRegistration()
        verify(repository).cancelRegistration()
    }

    @Test
    fun main() {
        val cards = mock(CardsRepository::class.java)
        val likes = mock(LikesRepository::class.java)
        val notifications = mock(NotificationsRepository::class.java)
        whenever(cards.foundCards).thenReturn(MutableStateFlow(null))
        whenever(cards.nearestFirst).thenReturn(MutableStateFlow(false))
        whenever(likes.newMatch).thenReturn(MutableStateFlow(null))
        val viewModel = CardsViewModel(cards, likes, notifications)
        val card = Card("adam", "Adam", "default", emptyList(), "Male", "01/01/1990", "",
                emptyMap(), 1.0, "", false, "")

        viewModel.like(card)
        verify(likes).like(card)
        viewModel.dislike(card)
        verify(likes).dislike(card)
        viewModel.registerForNotifications()
        verify(notifications).register()
        viewModel.findPeople()
        runBlocking { verify(cards).search() }
    }

    @Test
    fun settings() {
        val repository = mock(SettingsRepository::class.java)
        val account = mock(AccountRepository::class.java)
        whenever(repository.date).thenReturn(MutableStateFlow(null))
        whenever(repository.showMyLocation).thenReturn(MutableStateFlow(null))
        whenever(repository.sortByDistance).thenReturn(MutableStateFlow(null))
        val viewModel = SettingsViewModel(repository, account)

        viewModel.setDate("14/05/1997")
        verify(repository).setDate("14/05/1997")
        viewModel.setShowMyLocation(true)
        verify(repository).setShowMyLocation(true)
        viewModel.deleteAccount()
        verify(account).delete()
        viewModel.closeAccountDeletionError()
        verify(account).closeDeletionError()
        viewModel.restartMatches()
        verify(repository).restartMatches()
        viewModel.signOut()
        verify(account).signOut()
        viewModel.addMissingGeofireLocations()
        verify(repository).addMissingGeofireLocations()
    }

    @Test
    fun otherProfile() {
        val repository = mock(UserProfileRepository::class.java)
        val viewModel = UserProfileViewModel(repository)

        whenever(repository.currentUserId).thenReturn("me")
        assertEquals("me", viewModel.currentUserId)
        viewModel.unmatch("adam")
        verify(repository).unmatch("adam")
    }
}
