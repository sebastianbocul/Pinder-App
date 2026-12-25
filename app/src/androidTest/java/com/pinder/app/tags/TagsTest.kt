package com.pinder.app.tags

import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.performTextReplacement
import com.pinder.app.DeviceTest
import org.junit.Ignore
import org.junit.Test

@Ignore("Tags are switched off")
class TagsTest : DeviceTest() {
    @Test
    fun tag_isAdded_changedAndRemoved() {
        openApp()
        openTab("Tags")
        see(tag("uitest", "Any"))
        tapIcon("Add tag")
        tapInDialog("Save")
        see("Write a name")
        write("Name", "uitest")
        see("You already have this tag")
        val name = "uitest-new"
        see(hasText("Name") and hasSetTextAction()).performTextReplacement("#UItest-New ")
        tapInDialog("Save")
        see(tag(name, "Any"))
        waitForData("Users/$myId/tags/$name/gender", "Any")
        waitForData("Tags/$name/$myId", true)

        tap("#$name")
        see("Edit tag")
        tapInDialog("Male")
        tapInDialog("Save")
        see(tag(name, "Male"))
        waitForData("Users/$myId/tags/$name/gender", "Male")

        tapIcon("Remove tag $name")
        doNotSee("#$name")
        waitForData("Users/$myId/tags/$name", null)
        waitForData("Tags/$name/$myId", null)
        see(tag("uitest", "Any"))
    }

    @Test
    fun popularTag_canBecomeMine() {
        for (name in listOf("Adam", "Marek", "Tomek")) addPerson(name, tags = listOf("uitest-chess"))
        openApp()
        openTab("Tags")
        tap("Popular tags")
        tap(hasText("#uitest-chess") and hasText("3 people"))
        see("New tag")
        see(hasText("uitest-chess") and hasSetTextAction() and hasAnyAncestor(isDialog()))
        tapInDialog("Save")
        see(hasText("#uitest-chess") and hasText("4 people") and hasText("Yours"))
        waitForData("Tags/uitest-chess/$myId", true)
    }

    private fun tag(name: String, gender: String) = hasText("#$name") and hasText("$gender · 18–99 years · any distance")
}
