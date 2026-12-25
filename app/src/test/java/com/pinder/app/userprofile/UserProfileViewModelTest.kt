package com.pinder.app.userprofile

import com.pinder.app.MainDispatcherExtension
import com.pinder.app.MainDispatcherExtension.Companion.show
import com.pinder.app.cards.Card
import com.pinder.app.cards.CardsRepository
import com.pinder.app.common.Resource
import com.pinder.app.main.Route
import com.pinder.app.map.MapRepository
import com.pinder.app.map.MapUiState
import com.pinder.app.map.MapViewModel
import com.pinder.app.same
import com.pinder.app.textLike
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import org.mockito.Mockito.`when` as whenever

@ExtendWith(MainDispatcherExtension::class)
class UserProfileViewModelTest {
    private val adam = Card("adam", "Adam", "default", emptyList(), "Male", "01/01/1990", "#bike ", emptyMap(), 4.6, "Gdynia", false, "Bio")
    private val loaded = UserProfile("Loaded", "Male", "01/01/1990", "Gdynia", "Bio", 4.6, listOf("bike"), emptyList())
    private val profile = MutableStateFlow<UserProfile?>(null)
    private val isMatch = MutableStateFlow<Boolean?>(null)
    private val repository = mock(UserProfileRepository::class.java)
    private val reports = mock(ReportRepository::class.java)
    private val cards = mock(CardsRepository::class.java)

    @BeforeEach
    fun setup() {
        whenever(repository.currentUserId).thenReturn("me")
        whenever(repository.getProfile(anyString())).thenReturn(profile)
        whenever(repository.isMatch(anyString())).thenReturn(isMatch)
        whenever(cards.foundCards).thenReturn(MutableStateFlow(Resource.success(listOf(adam))))
    }

    @Test
    fun personFromACard_isShownWithoutLoading_andWaitsForAnAnswer() {
        val viewModel = open("adam", isOnCard = true)
        assertEquals(UserProfileUiState(adam.toProfile(), Relation.CARD), viewModel.uiState.value)
        verify(repository, never()).getProfile(anyString())
    }

    @Test
    fun cardForgottenByTheApp_isLoaded() {
        whenever(cards.foundCards).thenReturn(MutableStateFlow(null))
        val viewModel = open("adam", isOnCard = true)
        assertNull(viewModel.uiState.value.profile)
        profile.value = loaded
        assertEquals(UserProfileUiState(loaded, Relation.CARD), viewModel.uiState.value)
    }

    @Test
    fun personFromAChat_isLoaded_andIsAMatchUntilRemoved() {
        val viewModel = open("adam")
        profile.value = loaded
        assertEquals(UserProfileUiState(loaded, Relation.NOBODY), viewModel.uiState.value)
        isMatch.value = true
        assertEquals(Relation.MATCH, viewModel.uiState.value.relation)
        viewModel.unmatch()
        verify(repository).unmatch("adam")
        viewModel.block()
        verify(repository).block("adam")
    }

    @Test
    fun myOwnProfile_isRecognised() {
        assertEquals(Relation.ME, open("me").uiState.value.relation)
        verify(repository, never()).isMatch(anyString())
    }

    @Test
    fun report_isTrimmedAndDated_andTheUserIsToldOnce() {
        val viewModel = open("adam")
        viewModel.report(" \n")
        verifyNoInteractions(reports)
        viewModel.report(" Rude messages ")
        verify(reports).reportUser(same("adam"), same("Rude messages"), textLike("\\d{4}-\\d{2}-\\d{2}"))
        assertTrue(viewModel.uiState.value.isReportSent)
        viewModel.reportShown()
        assertFalse(viewModel.uiState.value.isReportSent)
    }

    @Test
    fun map_startsLoadingAtOnce() {
        val repository = mock(MapRepository::class.java)
        whenever(repository.currentUser).thenReturn(MutableStateFlow(null))
        whenever(repository.matches).thenReturn(MutableStateFlow(null))
        val viewModel = MapViewModel(repository)
        verify(repository).start()
        assertEquals(MapUiState(), viewModel.uiState.value)
    }

    private fun open(userId: String, isOnCard: Boolean = false) =
            UserProfileViewModel(Route.Profile(userId, isOnCard), repository, reports, cards).also { show(it.uiState) }
}
