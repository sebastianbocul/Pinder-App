package com.pinder.app.util

import com.google.android.gms.maps.model.LatLng
import com.pinder.app.models.Person
import com.pinder.app.models.TagsObject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class MatchingRulesTest {
    private val anyone = TagsObject("date", "Any", "18", "99", "1000")
    private val warsaw = LatLng(52.2224607, 20.9570382)

    /** In Gdynia, about 290 km from Warsaw. */
    private val natalie = Person("userId", "Natalie", "default", emptyList(), "Female", "19/01/1997", 54.4398, 18.5466069,
            "Gdynia", "Hello", listOf(anyone.copy(gender = "Female"), anyone.copy(tagName = "music")))

    private fun card(person: Person = natalie, vararg myTags: TagsObject = arrayOf(anyone), myAge: Int? = 30) =
            MatchingRules(myTags.toList(), "Female", myAge, warsaw).cardFor(person, likesMe = true)

    private fun withTag(tag: TagsObject) = natalie.copy(tags = listOf(tag))

    @Test
    fun matchingPerson_getsACardWithOnlyMutualTags() {
        val card = card(natalie, anyone, anyone.copy(tagName = "default"))!!
        assertEquals("userId", card.userId)
        assertEquals("Natalie", card.name)
        assertEquals("Gdynia", card.location)
        assertEquals("#date ", card.tags)
        assertEquals(mapOf("date" to true), card.mutualTagsMap)
        assertEquals(290.0, card.distance, 15.0)
        assertTrue(card.likesMe)
    }

    @Test
    fun withoutMutualTags_nobodyIsShown() {
        assertNull(card(natalie, anyone.copy(tagName = "bike")))
        assertNull(card(natalie.copy(tags = emptyList())))
    }

    @Test
    fun genderAgeAndDistance_haveToSuitMe() {
        assertNull(card(natalie, anyone.copy(gender = "Male")))
        assertNull(card(natalie, anyone.copy(ageMin = "90")))
        assertNull(card(natalie, anyone.copy(ageMax = "19")))
        assertNull(card(natalie, anyone.copy(distance = "100")))
    }

    @Test
    fun genderAgeAndDistance_haveToSuitThem() {
        assertNull(card(withTag(anyone.copy(gender = "Male"))))
        assertNull(card(withTag(anyone.copy(ageMin = "31"))))
        assertNull(card(withTag(anyone.copy(ageMax = "29"))))
        assertNull(card(withTag(anyone.copy(distance = "100"))))
        assertNotNull(card(withTag(anyone.copy(ageMin = "30", ageMax = "30"))))
    }

    @Test
    fun brokenOrMissingData_hidesThePerson() {
        assertNull(card(natalie.copy(dateOfBirth = "yesterday")))
        assertNull(card(withTag(anyone.copy(ageMin = "young"))))
        assertNull(card(natalie, anyone.copy(distance = "")))
        assertNull(card(myAge = null))
        assertNull(card(natalie.copy(sex = null), anyone.copy(gender = "Female")))
        assertNotNull(card(natalie.copy(sex = null)))
    }
}
