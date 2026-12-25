package com.pinder.app.location

import com.google.android.gms.maps.model.LatLng
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

class ApproximateLocationTest {
    @Test
    fun exactPlace_isRoundedToTheArea() {
        val area = ApproximateLocation.round(52.2296756, -21.0122287)

        assertEquals(52.23, area.latitude)
        assertEquals(-21.01, area.longitude)
    }

    @Test
    fun neighbours_haveTheSameLocation() {
        assertEquals(ApproximateLocation.round(52.2296, 21.0122), ApproximateLocation.round(52.2311, 21.0099))
    }

    @Test
    fun markersOfNeighbours_areApartButInTheSameArea() {
        val adam = ApproximateLocation.getMarkerPosition("test-adam", 52.23, 21.01)
        val marek = ApproximateLocation.getMarkerPosition("test-marek", 52.23, 21.01)

        assertNotEquals(adam, marek)
        assertEquals(adam, ApproximateLocation.getMarkerPosition("test-adam", 52.23, 21.01))
        for (marker in arrayOf<LatLng>(adam, marek)) {
            assertEquals(ApproximateLocation.round(52.23, 21.01), ApproximateLocation.round(marker.latitude, marker.longitude))
        }
    }
}
