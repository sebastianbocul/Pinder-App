package com.pinder.app.cards

import com.pinder.app.MainDispatcherExtension
import com.pinder.app.MainDispatcherExtension.Companion.show
import com.pinder.app.common.Event
import com.pinder.app.common.Resource
import com.pinder.app.notifications.NotificationsRepository
import com.pinder.app.settings.PhoneSettings
import com.pinder.app.tags.Preferences
import com.pinder.app.tags.TagsObject
import com.pinder.app.tags.TagsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when` as whenever

@ExtendWith(MainDispatcherExtension::class)
class CardsViewModelTest {
    private val found = MutableStateFlow<Resource<List<Card>>?>(null)
    private val matches = MutableStateFlow<Event<Card>?>(null)
    private val nearestFirst = MutableStateFlow(true)
    private val cards = mock(CardsRepository::class.java)
    private val likes = mock(LikesRepository::class.java)
    private val tags = mock(TagsRepository::class.java)
    private val myTags = MutableStateFlow<Resource<List<TagsObject>>?>(null)
    private val notifications = mock(NotificationsRepository::class.java)
    private val near = card("near", 1.0, false)
    private val far = card("far", 50.0, false)
    private val fan = card("fan", 90.0, true)
    private lateinit var viewModel: CardsViewModel

    @BeforeEach
    fun setup() {
        whenever(cards.foundCards).thenReturn(found)
        whenever(likes.newMatch).thenReturn(matches)
        whenever(cards.nearestFirst).thenReturn(nearestFirst)
        whenever(tags.allTags).thenReturn(myTags)
        viewModel = CardsViewModel(cards, likes, tags, notifications, mock(PhoneSettings::class.java))
        show(viewModel.uiState)
    }

    @Test
    fun beforeTheSearch_peopleAreLoading() {
        assertEquals(CardsUiState(Resource.Status.LOADING), viewModel.uiState.value)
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
        assertEquals(Resource.Status.SUCCESS, viewModel.uiState.value.status)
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
        assertEquals(Resource.Status.LOADING, viewModel.uiState.value.status)
        finish(near)
        assertEquals(listOf("near"), shown())
    }

    @Test
    fun errorsAndMissingTags_areShown() {
        found.value = Resource.error("No internet", null)
        assertEquals(CardsUiState(Resource.Status.ERROR, emptyList()), viewModel.uiState.value)
        found.value = Resource.emptydata(ArrayList())
        assertEquals(CardsUiState(Resource.Status.EMPTY, emptyList()), viewModel.uiState.value)
    }

    @Test
    fun newMatch_isShownUntilItIsClosed_andOnlyOnce() {
        val event: Event<Card> = Event(near)
        matches.value = event
        assertEquals(near, viewModel.uiState.value.newMatch)

        viewModel.closeNewMatch()
        matches.value = event
        assertNull(viewModel.uiState.value.newMatch)
    }

    @Test
    fun preferences_areReadFromTheirTag_andSavedInIt() {
        assertNull(viewModel.uiState.value.preferences)
        myTags.value = Resource.success(listOf(TagsObject("bike", "Any", "18", "99", "5"), TagsObject("default", "Female", "25", "35", "50")))
        assertEquals(Preferences("Female", 25, 35, 50), viewModel.uiState.value.preferences)
        viewModel.savePreferences(Preferences("Male", 30, 40, null))
        verify(tags).addTag(TagsObject("default", "Male", "30", "40", "100000"))
        runBlocking { verify(cards).search(false) }
    }

    @Test
    fun withoutSavedPreferences_everybodyIsWelcome() {
        myTags.value = Resource.success(emptyList())
        assertEquals(Preferences("Any", 18, 99, null), viewModel.uiState.value.preferences)
    }

    @Test
    fun answersAndSearches_arePassedOn() {
        verify(notifications).register()
        viewModel.like(near)
        verify(likes).like(near)
        viewModel.dislike(far)
        verify(likes).dislike(far)
        viewModel.findPeople(again = true)
        runBlocking { verify(cards).search(true) }
    }

    private fun finish(vararg cards: Card) {
        found.value = Resource.success(cards.toList())
    }

    private fun shown(): List<String> {
        return viewModel.uiState.value.cards.map { it.userId }
    }

    private fun card(id: String, distance: Double, likesMe: Boolean): Card {
        return Card(id, id, "default", emptyList(), "Female", "01/01/1990", "", emptyMap(),
                distance, "", likesMe, "")
    }
}
