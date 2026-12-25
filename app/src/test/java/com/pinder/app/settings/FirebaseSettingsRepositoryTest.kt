package com.pinder.app.settings

import com.firebase.geofire.GeoFire
import com.pinder.app.FakeFirebase
import com.pinder.app.FakePreferences
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.doAnswer
import org.mockito.Mockito.mockConstruction

class FirebaseSettingsRepositoryTest {
    private val firebase = FakeFirebase("me")
    private val phone = FakePreferences()

    @BeforeEach
    fun setup() {
        firebase.set("Users/me/dateOfBirth", "14/05/1997")
        firebase.set("Users/me/showMyLocation", true)
        firebase.set("Users/me/sortByDistance", false)
    }

    @AfterEach
    fun tearDown() {
        firebase.close()
    }

    @Test
    fun savedSettings_areLoaded() {
        val settings = FirebaseSettingsRepository(firebase.auth, firebase.database, phone.preferences)

        assertEquals("14/05/1997", settings.date.value!!.data)
        assertEquals(true, settings.showMyLocation.value!!.data)
        assertEquals(false, settings.sortByDistance.value!!.data)
    }

    @Test
    fun missingSettings_getDefaultValues() {
        firebase.set("Users/me", mapOf("name" to "Ania"))
        val settings = FirebaseSettingsRepository(firebase.auth, firebase.database, phone.preferences)

        assertEquals("01/01/2000", settings.date.value!!.data)
        assertEquals(false, settings.showMyLocation.value!!.data)
        assertEquals("01/01/2000", firebase.get("Users/me/dateOfBirth"))
        assertEquals(false, firebase.get("Users/me/showMyLocation"))
        assertEquals(false, firebase.get("Users/me/sortByDistance"))
    }

    @Test
    fun changes_areShownAndSavedAtOnce() {
        val settings = FirebaseSettingsRepository(firebase.auth, firebase.database, phone.preferences)
        settings.setDate("01/02/1990")
        settings.setShowMyLocation(false)
        settings.setSortByDistance(true)

        assertEquals("01/02/1990", settings.date.value!!.data)
        assertEquals(false, settings.showMyLocation.value!!.data)
        assertEquals(true, settings.sortByDistance.value!!.data)
        assertEquals("01/02/1990", firebase.get("Users/me/dateOfBirth"))
        assertEquals(false, firebase.get("Users/me/showMyLocation"))
        assertEquals(true, firebase.get("Users/me/sortByDistance"))
    }

    @Test
    fun restartedMatches_areRemovedOnBothSides() {
        firebase.set("Geofire/me/g", "u5")
        firebase.set("Geofire/adam/g", "u5")
        firebase.set("Users/me/connections/matches/adam/ChatId", "chat1")
        firebase.set("Users/me/connections/yes/adam", true)
        firebase.set("Users/adam/connections/matches/me/ChatId", "chat1")
        firebase.set("Users/adam/connections/yes/me", true)
        firebase.set("Users/adam/connections/nope/me", true)
        firebase.set("Users/adam/connections/nope/ewa", true)
        FirebaseSettingsRepository(firebase.auth, firebase.database, phone.preferences).restartMatches()

        assertNull(firebase.get("Users/me/connections/matches"))
        // Whom Adam likes is Adam's decision
        assertEquals(true, firebase.get("Users/me/connections/yes/adam"))
        assertEquals(mapOf("nope" to mapOf("ewa" to true)), firebase.get("Users/adam/connections"))
    }

    @Test
    fun missingSearchLocations_areAdded() {
        firebase.set("Users/adam/location/latitude", 52.2224607)
        firebase.set("Users/adam/location/longitude", 20.9570382)
        firebase.set("Users/ewa/location/latitude", 54.0)
        firebase.set("Users/ewa/location/longitude", 18.0)
        firebase.set("Geofire/ewa/g", "u5")
        val added = mutableListOf<String>()
        mockConstruction(GeoFire::class.java) { geoFire, _ ->
            doAnswer { added.add("${it.getArgument<Any>(0)} ${it.getArgument<Any>(1)}") }.`when`(geoFire).setLocation(any(), any(), any())
        }.use {
            FirebaseSettingsRepository(firebase.auth, firebase.database, phone.preferences).addMissingGeofireLocations()
        }

        assertEquals(1, added.size)
        assertTrue(added[0].startsWith("adam ") && added[0].contains("52.22, 20.96"), added[0])
    }

    @Test
    fun sortByDistance_isSavedOnThePhoneToo() {
        FirebaseSettingsRepository(firebase.auth, firebase.database, phone.preferences).setSortByDistance(true)
        // The search for people reads it from there as text
        assertEquals(mapOf("sortByDistance" to "true"), phone.values)
        assertEquals(true, firebase.get("Users/me/sortByDistance"))
    }
}
