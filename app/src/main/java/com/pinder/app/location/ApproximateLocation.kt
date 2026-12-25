package com.pinder.app.location

import com.google.android.gms.maps.model.LatLng
import com.pinder.app.common.read

/** Other users can read a saved location, so only the area is saved and never the exact place. */
object ApproximateLocation {
    // Hundredths of a degree: a grid of about 1 km
    private const val GRID = 100.0
    private const val MAX_MARKER_OFFSET = 0.004

    @JvmStatic
    fun round(latitude: Double, longitude: Double) =
            LatLng(Math.round(latitude * GRID) / GRID, Math.round(longitude * GRID) / GRID)

    /**
     * People from one area have the same location. This moves their markers apart, always by the
     * same distance for the same user, so that each can be tapped.
     */
    @JvmStatic
    fun getMarkerPosition(userId: String, latitude: Double, longitude: Double): LatLng {
        val hash = userId.hashCode()
        return LatLng(latitude + getOffset(hash and 0xFFFF), longitude + getOffset(hash ushr 16))
    }

    private fun getOffset(value: Int) = (value / 65535.0 * 2 - 1) * MAX_MARKER_OFFSET
}
