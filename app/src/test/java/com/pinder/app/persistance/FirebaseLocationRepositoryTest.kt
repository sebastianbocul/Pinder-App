package com.pinder.app.persistance

import com.firebase.geofire.GeoFire
import com.firebase.geofire.GeoLocation
import com.google.android.gms.maps.model.LatLng
import com.pinder.app.FakeFirebase
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.doAnswer
import org.mockito.Mockito.mock
import org.mockito.Mockito.mockConstruction

class FirebaseLocationRepositoryTest {
    private val firebase = FakeFirebase("me")
    private var area: LatLng? = null
    private val phone = mock(DeviceLocation::class.java) {
        it.getArgument<DeviceLocation.OnLocation>(0).onLocation(area, null)
        null
    }
    private val location = FirebaseLocationRepository(phone, firebase.auth, firebase.database)

    @AfterEach
    fun tearDown() = firebase.close()

    @Test
    fun myLocation_isSaved() {
        area = LatLng(52.23, 21.01)
        val searchLocations = ArrayList<String>()
        mockConstruction(GeoFire::class.java) { mock, _ ->
            doAnswer { searchLocations += "${it.getArgument<String>(0)} ${it.getArgument<GeoLocation>(1).latitude}" }
                    .`when`(mock).setLocation(any(), any(), any())
        }.use { assertEquals(LatLng(52.23, 21.01), findMe()) }

        assertEquals(52.23, firebase.get("Users/me/location/latitude"))
        assertEquals(21.01, firebase.get("Users/me/location/longitude"))
        assertEquals(listOf("me 52.23"), searchLocations)
    }

    @Test
    fun unknownLocation_theLastOneIsUsed() {
        assertNull(findMe())
        firebase.set("Geofire/me/l", listOf(52.2, 21.0))
        assertEquals(LatLng(52.2, 21.0), findMe())
        firebase.denyReading("Geofire/me")
        assertNull(findMe())
    }

    @Test
    fun savedLocation_hasNoStreetAddress() {
        val updates = FirebaseLocationRepository.locationUpdates(LatLng(52.23, 21.01), null)
        assertEquals(52.23, updates["latitude"])
        assertEquals("Not found", updates["locality"])
        assertTrue("address" in updates)
        assertNull(updates["address"])
    }

    private fun findMe() = runBlocking { location.findMe() }
}
