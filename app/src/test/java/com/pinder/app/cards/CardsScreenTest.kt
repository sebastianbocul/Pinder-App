package com.pinder.app.cards

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.percentOffset
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.topCenter
import com.pinder.app.common.Resource.Status
import com.pinder.app.tags.Preferences
import com.pinder.app.ui.PinderTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CardsScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private var state by mutableStateOf(CardsUiState())
    private var answerFromProfile by mutableStateOf<Answer?>(null)
    private val events = mutableListOf<String>()

    @Test
    fun card_showsTheMostImportantThings() {
        show(card("Adam"))
        compose.onNodeWithText("Adam, ", substring = true).assertIsDisplayed()
        compose.onNodeWithText("5 km away").assertIsDisplayed()
        compose.onNodeWithText("#bike #music").assertIsDisplayed()
        compose.onNodeWithText("Likes you").assertDoesNotExist()
    }

    @Test
    fun nextCard_isNotReadBeforeItsTurn() {
        show(card("Adam"), card("Ewa"))
        compose.onNodeWithText("Ewa, ", substring = true).assertDoesNotExist()
        compose.onNodeWithContentDescription("Dislike").performClick()
        compose.onNodeWithText("Ewa, ", substring = true).assertIsDisplayed()
    }

    @Test
    fun cardOfSomeoneWhoLikesMe_saysIt() {
        show(card("Adam", likesMe = true))
        compose.onNodeWithText("Likes you").assertIsDisplayed()
    }

    @Test
    fun swipingRight_likes_andLeft_dislikes() {
        show(card("Adam"), card("Ewa"), card("Ola"))
        swipeCard("Adam", 250f)
        swipeCard("Ewa", -250f)

        assertEquals(listOf("like Adam", "dislike Ewa"), events)
        compose.onNodeWithText("Ola, ", substring = true).assertIsDisplayed()
    }

    @Test
    fun cardMovedOnlyALittle_comesBack() {
        show(card("Adam"))
        swipeCard("Adam", 45f, durationMillis = 2000)

        assertEquals(emptyList<String>(), events)
        compose.onNodeWithText("Adam, ", substring = true).assertIsDisplayed()
    }

    @Test
    fun buttons_answerTheFirstCard() {
        show(card("Adam"), card("Ewa"))
        compose.onNodeWithContentDescription("Dislike").performClick()
        compose.onNodeWithContentDescription("Like").performClick()
        compose.waitForIdle()
        assertEquals(listOf("dislike Adam", "like Ewa"), events)
    }

    @Test
    fun buttonTappedTwiceQuickly_answersOnce() {
        show(card("Adam"), card("Ewa"))
        compose.mainClock.autoAdvance = false
        compose.onNodeWithContentDescription("Like").performClick()
        compose.mainClock.advanceTimeBy(50)
        compose.onNodeWithContentDescription("Like").performClick()
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertEquals(listOf("like Adam"), events)
    }

    @Test
    fun tappedCard_opensTheProfile() {
        show(card("Adam"))
        compose.onNodeWithText("Adam, ", substring = true).performClick()
        assertEquals(listOf("profile Adam"), events)
    }

    @Test
    fun answerFromTheProfile_isGivenToThatPersonOnly() {
        show(card("Adam"), card("Ewa"))
        answerFromProfile = Answer("Ewa", true)
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1000)
        compose.waitForIdle()
        assertEquals(emptyList<String>(), events)

        answerFromProfile = Answer("Adam", false)
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1000)
        compose.waitForIdle()
        assertEquals("dislike Adam", events.first())
    }

    @Test
    fun whileSearching_thereIsProgress_andNoButtons() {
        showState(CardsUiState(Status.LOADING, emptyList()))
        compose.onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate)).assertIsDisplayed()
        compose.onNodeWithContentDescription("Like").assertDoesNotExist()
    }

    @Test
    fun afterTheLastCard_theSearchCanBeRepeatedOrChanged() {
        show(card("Adam"))
        compose.onNodeWithContentDescription("Like").performClick()
        compose.onNodeWithText("You have seen everybody nearby", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Look again").performClick()
        compose.onNodeWithText("Change preferences").performClick()
        assertEquals(listOf("like Adam", "again", "preferences"), events)
    }

    @Test
    fun photosOfACard_changeAfterTappingItsSides_andTheTextOpensTheProfile() {
        show(card("Adam").copy(images = listOf("a", "b", "c")))
        val photos = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
        photos.performTouchInput { click(percentOffset(0.9f, 0.3f)) }
        photos.performTouchInput { click(percentOffset(0.1f, 0.3f)) }
        assertEquals(emptyList<String>(), events)
        compose.onNodeWithText("Adam, ", substring = true).performClick()
        assertEquals(listOf("profile Adam"), events)
    }

    @Test
    fun onlyPhoto_opensTheProfile() {
        show(card("Adam"))
        compose.onNodeWithText("Adam, ", substring = true).performTouchInput { click(topCenter - Offset(0f, 20f)) }
        assertEquals(listOf("profile Adam"), events)
    }

    @Test
    fun preferences_canBeOpenedOnceTheyAreLoaded() {
        show(card("Adam"))
        compose.onNodeWithContentDescription("Whom are you looking for?").assertIsNotEnabled()
        state = state.copy(preferences = Preferences())
        compose.onNodeWithContentDescription("Whom are you looking for?").performClick()
        assertEquals(listOf("preferences"), events)
    }

    @Test
    fun error_isShown() {
        showState(CardsUiState(Status.ERROR, emptyList()))
        compose.onNodeWithText("People could not be loaded", substring = true).assertIsDisplayed()
    }

    @Test
    fun newMatch_canBeWrittenToOrClosed() {
        compose.setContent {
            PinderTheme { NewMatchScreen(card("Adam"), "default", onWrite = { events += "write" }, onClose = { events += "close" }) }
        }
        compose.onNodeWithText("You and Adam like each other.").assertIsDisplayed()
        compose.onNodeWithText("Write a message").performScrollTo().performClick()
        compose.onNodeWithText("Keep looking").performScrollTo().performClick()
        assertEquals(listOf("write", "close"), events)
    }

    private fun swipeCard(name: String, distance: Float, durationMillis: Long = 200) {
        compose.onNodeWithText("$name, ", substring = true).performTouchInput {
            swipe(center, center + Offset(distance, 0f), durationMillis)
        }
        compose.waitForIdle()
    }

    private fun show(vararg cards: Card) = showState(CardsUiState(Status.SUCCESS, cards.toList()))

    private fun showState(first: CardsUiState) {
        state = first
        compose.setContent {
            PinderTheme {
                CardsScreen(state, answerFromProfile,
                        onAnswer = { card, isLiked ->
                            events += (if (isLiked) "like " else "dislike ") + card.name
                            state = state.copy(cards = state.cards - card)
                        },
                        onOpenProfile = { events += "profile ${it.name}" },
                        onOpenPreferences = { events += "preferences" },
                        onSearchAgain = { events += "again" })
            }
        }
    }

    private fun card(name: String, likesMe: Boolean = false) = Card(name, name, "default", emptyList(), "Male", "01/01/1990",
            "#bike #music ", emptyMap(), 4.6, "", likesMe, "")
}
