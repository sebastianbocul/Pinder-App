package com.pinder.app.cards

import com.pinder.app.MainDispatcherExtension
import com.pinder.app.MainDispatcherExtension.Companion.show
import com.pinder.app.common.Event
import com.pinder.app.common.Resource
import com.pinder.app.notifications.NotificationsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when` as whenever

@ExtendWith(MainDispatcherExtension::class)
class CardsViewModelTest {
    private val found = MutableStateFlow<Resource<List<Card>>?>(null)
    private val matches = MutableStateFlow<Event<Card>?>(null)
    private val nearestFirst = MutableStateFlow(true)
    private val cards = mock(CardsRepository::class.java)
    private val likes = mock(LikesRepository::class.java)
    private val near = card("near", 1.0, false)
    private val far = card("far", 50.0, false)
    private val fan = card("fan", 90.0, true)
    private lateinit var viewModel: CardsViewModel

    @BeforeEach
    fun setup() {
        whenever(cards.foundCards).thenReturn(found)
        whenever(likes.newMatch).thenReturn(matches)
        whenever(cards.nearestFirst).thenReturn(nearestFirst)
        viewModel = CardsViewModel(cards, likes, mock(NotificationsRepository::class.java))
        show(viewModel.state)
        show(viewModel.newMatch)
    }

    @Test
    fun beforeTheSearch_thereIsNoState() {
        assertNull(viewModel.state.value)
    }

    @Test
    fun whoLikesMe_isFirst_andThenWhoIsNear() {
        finish(far, near, fan)
        assertEquals(listOf("fan", "near", "far"), shown())
    }

    @Test
    fun withoutSortingByDistance_othersKeepTheirOrder() {
        nearestFirst.value = false
        finish(far, near, fan)
        assertEquals(listOf("fan", "far", "near"), shown())
        nearestFirst.value = true
        assertEquals(listOf("fan", "near", "far"), shown())
    }

    @Test
    fun answeredCards_disappear() {
        finish(far, near, fan)
        viewModel.removeCard(fan)
        assertEquals(listOf("near", "far"), shown())
        viewModel.removeCard(near)
        viewModel.removeCard(far)
        viewModel.removeCard(far)
        assertEquals(emptyList<Any>(), shown())
        assertEquals(Resource.Status.SUCCESS, viewModel.state.value!!.status)
    }

    @Test
    fun answeredCard_doesNotComeBackWithTheSameResults() {
        finish(near, far)
        viewModel.removeCard(near)
        finish(near, far)
        assertEquals(listOf("far"), shown())
    }

    @Test
    fun newSearch_canReturnThePersonAgain() {
        finish(near)
        viewModel.removeCard(near)
        found.value = Resource.loading(ArrayList())
        assertEquals(Resource.Status.LOADING, viewModel.state.value!!.status)
        finish(near)
        assertEquals(listOf("near"), shown())
    }

    @Test
    fun errorsAndMissingTags_areShown() {
        found.value = Resource.error("No internet", null)
        assertEquals(CardsState(Resource.Status.ERROR, emptyList()), viewModel.state.value)
        found.value = Resource.emptydata(ArrayList())
        assertEquals(CardsState(Resource.Status.EMPTY, emptyList()), viewModel.state.value)
    }

    @Test
    fun newMatch_isShownUntilItIsClosed_andOnlyOnce() {
        val event: Event<Card> = Event(near)
        matches.value = event
        assertEquals(near, viewModel.newMatch.value)

        viewModel.closeNewMatch()
        matches.value = event
        assertNull(viewModel.newMatch.value)
    }

    private fun finish(vararg cards: Card) {
        found.value = Resource.success(cards.toList())
    }

    private fun shown(): List<String> {
        return viewModel.state.value!!.cards.map { it.userId }
    }

    private fun card(id: String, distance: Double, likesMe: Boolean): Card {
        return Card(id, id, "default", emptyList(), "Female", "01/01/1990", "", emptyMap(),
                distance, "", likesMe, "")
    }
}
