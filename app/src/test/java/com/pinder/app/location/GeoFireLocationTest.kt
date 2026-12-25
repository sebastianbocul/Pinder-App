package com.pinder.app.location

import com.google.firebase.database.DataSnapshot
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when` as whenever

class GeoFireLocationTest {
    @Test
    fun toLatLng_readsLatitudeFirst() {
        val latitude = mock(DataSnapshot::class.java)
        whenever(latitude.value).thenReturn(52.2224607)
        val longitude = mock(DataSnapshot::class.java)
        whenever(longitude.value).thenReturn(20.9570382)
        val location = mock(DataSnapshot::class.java)
        whenever(location.child("0")).thenReturn(latitude)
        whenever(location.child("1")).thenReturn(longitude)

        val result = GeoFireLocation.toLatLng(location)

        assertEquals(52.2224607, result.latitude)
        assertEquals(20.9570382, result.longitude)
    }
}
