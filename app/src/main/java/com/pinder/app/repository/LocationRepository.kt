package com.pinder.app.repository

import com.google.android.gms.maps.model.LatLng

interface LocationRepository {
    /** Finds and saves the area I am in. When the phone does not know it, returns the last saved one, or null. */
    suspend fun findMe(): LatLng?
}
