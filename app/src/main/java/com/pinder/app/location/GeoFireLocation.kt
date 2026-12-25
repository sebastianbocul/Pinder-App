package com.pinder.app.location

import com.google.android.gms.maps.model.LatLng
import com.google.firebase.database.DataSnapshot

object GeoFireLocation {
    /** Reads the "l" node written by GeoFire, which stores latitude at index 0 and longitude at index 1. */
    @JvmStatic
    fun toLatLng(location: DataSnapshot) =
            LatLng(location.child("0").value.toString().toDouble(), location.child("1").value.toString().toDouble())
}
