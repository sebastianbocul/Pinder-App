package com.pinder.app

import com.pinder.app.cards.Card
import com.pinder.app.cards.CardsRepository
import com.pinder.app.cards.CardsViewModel
import com.pinder.app.cards.LikesRepository
import com.pinder.app.notifications.NotificationsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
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
    fun cards() {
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
        verify(notifications).register()
        viewModel.findPeople()
        runBlocking { verify(cards).search() }
    }
}
