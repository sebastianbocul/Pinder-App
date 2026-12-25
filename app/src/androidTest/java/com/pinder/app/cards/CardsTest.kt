package com.pinder.app.cards

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import com.pinder.app.DeviceTest
import com.pinder.app.LocalFirebase
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CardsTest : DeviceTest() {
    @Test
    fun likingSomebodyWhoLikesMe_isAMatch_andAMessageCanBeSent() {
        val adam = addPerson("Adam", likesMe = true)
        openApp()
        see(card("Adam"))
        see("Likes you", substring = true)
        tapIcon("Like")
        see("0 km apart, almost")
        see("You and Adam like each other.")
        waitForData("Users/$adam/connections/yes/$myId", true)
        val match = LocalFirebase.read("Users/$myId/connections/matches/$adam") as JSONObject
        assertEquals("both have the same chat", match.toString(), LocalFirebase.read("Users/$adam/connections/matches/$myId").toString())

        tap("Write a message")
        see("You and Adam like each other.\nSay hi!")
        see(hasSetTextAction())
        write("Message", "Hi Adam!")
        tapIcon("Send")
        see("Hi Adam!")
        val chat = "Chat/${match.getString("ChatId")}"
        waitUntil("the message is saved") { LocalFirebase.read(chat).toString().contains("Hi Adam!") }
    }

    @Test
    fun peopleWhoLikeMe_areFirst_andAnswersAreSaved() {
        val marek = addPerson("Marek")
        val adam = addPerson("Adam", likesMe = true)
        openApp()
        see(card("Adam"))
        tapIcon("Dislike")
        see(card("Marek"))
        waitForData("Users/$adam/connections/nope/$myId", true)

        // With a finger instead of the button
        see(card("Marek")).performTouchInput { swipeRight() }
        see("Look again")
        waitForData("Users/$marek/connections/yes/$myId", true)
        assertFalse("nobody liked me back", LocalFirebase.exists("Users/$myId/connections/matches"))
    }

    @Test
    fun personDislikedByMistake_canComeBack() {
        val marek = addPerson("Marek")
        openApp()
        see(card("Marek"))
        tapIcon("Dislike")
        see("Look again")
        waitForData("Users/$marek/connections/nope/$myId", true)
        tapIcon("Bring the last person back")
        see(card("Marek"))
        waitForData("Users/$marek/connections/nope/$myId", null)
        tapIcon("Like")
        waitForData("Users/$marek/connections/yes/$myId", true)
    }

    @Test
    fun profileOpenedFromACard_canBeAnswered() {
        val marek = addPerson("Marek")
        openApp()
        tap(card("Marek"))
        see("Marek likes long walks")
        tapIcon("Like")
        see("Look again")
        waitForData("Users/$marek/connections/yes/$myId", true)
    }

    @Test
    fun changedPreferences_findOtherPeople() {
        addPerson("Marek")
        addPerson("Ewa", sex = "Female")
        openApp()
        see(hasText("$AGE · ", substring = true) and hasClickAction())
        tapIcon("Whom are you looking for?")
        tapInDialog("Female")
        tapInDialog("Save")
        see(card("Ewa"))
        waitForData("Users/$myId/tags/default/gender", "Female")
        waitForData("Users/$myId/tags/default/minAge", AGE)
        tapIcon("Dislike")
        // Marek does not fit
        see("Look again")
    }

    @Test
    fun afterTheLastCard_newPeopleCanBeFound() {
        openApp()
        see("Look again")
        addPerson("Marek")
        tap("Look again")
        see(card("Marek"))
    }

    private fun card(name: String) = hasText("$name is close") and hasClickAction()

    private fun see(text: String, substring: Boolean) = see(hasText(text, substring = substring))
}
