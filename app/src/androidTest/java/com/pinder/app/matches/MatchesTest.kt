package com.pinder.app.matches

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollTo
import com.pinder.app.DeviceTest
import com.pinder.app.LocalFirebase
import org.junit.Ignore
import org.junit.Test

class MatchesTest : DeviceTest() {
    @Test
    fun matches_showLastMessages() {
        addMatch("Adam", listOf("uitest-coffee"), false to "Coffee on Saturday?")
        addMatch("Tomek", listOf("uitest-chess"), false to "Hello", true to "Chess?")
        addMatch("Marek")
        openApp()
        openTab("Matches")
        see(match("Adam", "Coffee on Saturday?"))
        see(match("Tomek", "You: Chess?"))
        see("New, say hi!")
        see("Marek")
        see(match("Adam", "Coffee on Saturday?") and hasContentDescription("New message"))
        // Only what somebody else wrote last
        see(hasContentDescription("1 unread conversation"))

        // Tags are switched off
        // tap(hasText("#uitest-coffee") and isSelectable())
        // doNotSee("Tomek")
        // see(match("Adam", "Coffee on Saturday?"))
        // tap(hasText("All") and isSelectable())
        // see(match("Tomek", "You: Chess?"))
    }

    @Test
    fun chat_sendsAndReceivesMessages() {
        val adam = addMatch("Adam", messages = arrayOf(false to "Coffee on Saturday?"))
        openApp()
        openTab("Matches")
        tap("Adam")
        see("Coffee on Saturday?")
        see(hasContentDescription("Send")).assertIsNotEnabled()
        write("Message", "Sure, at eleven")
        tapIcon("Send")
        see("Sure, at eleven")
        waitUntil("the message is saved") { LocalFirebase.read("Chat/${chatWith(adam)}").toString().contains("Sure, at eleven") }

        addMessage(adam, "z", isMine = false, "See you!")
        see("See you!")
        tapIcon("Back")
        see(match("Adam", "See you!"))
        doNotSee(hasContentDescription("New message"))
        addMessage(adam, "zz", isMine = false, "Are you there?")
        see(match("Adam", "Are you there?") and hasContentDescription("New message"))
    }

    @Test
    fun matchCanBeReportedAndRemoved() {
        val adam = addMatch("Adam", messages = arrayOf(false to "Coffee on Saturday?"))
        openApp()
        openTab("Matches")
        tap("Adam")
        tap("Adam")
        see("Adam likes long walks")
        tap("Report")
        see("Report Adam?")
        write("What happened?", "Only a test")
        tapInDialog("Also block this person")
        tapInDialog("Send")
        waitUntil("the report is saved") { LocalFirebase.read("Reports/$adam").toString().contains("Only a test") }

        tap("Unmatch")
        see("Unmatch Adam?")
        tapInDialog("Unmatch")
        see("No matches yet.\nWhen you and someone like each other, they will appear here.")
        for (path in listOf("Users/$myId/connections/matches/$adam", "Users/$adam/connections/matches/$myId", "Chat/${chatWith(adam)}")) {
            waitForData(path, null)
        }
    }

    @Test
    fun matchCanBeBlocked_andFoundAgainAfterUnblocking() {
        val adam = addMatch("Adam", messages = arrayOf(false to "Coffee on Saturday?"))
        openApp()
        openTab("Matches")
        tap("Adam")
        tap("Adam")
        see("Adam likes long walks")
        tap("Block")
        see("Block Adam?")
        tapInDialog("Block")
        see("No matches yet.\nWhen you and someone like each other, they will appear here.")
        waitForData("Users/$myId/connections/blocked/$adam", true)
        waitForData("Users/$adam/connections/matches/$myId", null)
        waitForData("Chat/${chatWith(adam)}", null)
        openTab("Discover")
        see("Look again")

        openTab("Profile")
        tap("Settings")
        see("Blocked people").performScrollTo()
        tap("Blocked people")
        see("Adam")
        tap("Unblock")
        see("Unblock Adam?")
        tapInDialog("Unblock")
        see("You have not blocked anybody.")
        waitForData("Users/$myId/connections/blocked/$adam", null)
        tapIcon("Back")
        tapIcon("Back")
        openTab("Discover")
        tap("Look again")
        see(hasText("Adam likes long walks", substring = true))
    }

    @Test
    fun somebodyWhoUnmatchedMe_cannotGetMessages() {
        val adam = addMatch("Adam", messages = arrayOf(false to "Coffee on Saturday?"))
        openApp()
        openTab("Matches")
        tap("Adam")
        see("Coffee on Saturday?")
        LocalFirebase.update(mapOf(
                "Users/$myId/connections/matches/$adam" to null, "Users/$adam/connections/matches/$myId" to null,
                "Chat/${chatWith(adam)}" to null, "ChatMembers/${chatWith(adam)}" to null))
        see("You are not a match any more, so you cannot send messages here.")
    }

    @Ignore("The map is switched off")
    @Test
    fun map_opensAndCloses() {
        addMatch("Adam")
        openApp()
        openTab("Matches")
        see("Adam")
        tapIcon("Map of matches")
        // People on it are drawn by Google Maps, which Compose tests cannot see
        doNotSee("Adam")
        tapIcon("Back")
        see("Adam")
    }

    private fun match(name: String, message: String) = hasText(name) and hasText(message)
}
