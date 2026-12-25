package com.pinder.app.persistance

import android.location.Address
import com.firebase.geofire.GeoFire
import com.firebase.geofire.GeoLocation
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.pinder.app.repository.LocationRepository
import com.pinder.app.util.GeoFireLocation
import com.pinder.app.util.read
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

class FirebaseLocationRepository(
        private val deviceLocation: DeviceLocation,
        private val auth: FirebaseAuth,
        private val database: DatabaseReference) : LocationRepository {
    override suspend fun findMe(): LatLng? {
        val myId = auth.currentUser!!.uid
        val locations = database.child("Geofire")
        val (area, place) = askPhone()
        if (area == null) {
            return locations.child(myId).child("l").read()?.takeIf { it.exists() }?.let(GeoFireLocation::toLatLng)
        }
        GeoFire(locations).setLocation(myId, GeoLocation(area.latitude, area.longitude)) { _, _ -> }
        database.child("Users").child(myId).child("location").updateChildren(locationUpdates(area, place))
        return area
    }

    private suspend fun askPhone(): Pair<LatLng?, Address?> = suspendCancellableCoroutine { continuation ->
        deviceLocation.getLastLocation { area, place -> continuation.resume(area to place) }
    }

    companion object {
        @JvmStatic
        fun locationUpdates(area: LatLng, place: Address?): Map<String, Any?> = mapOf(
                "latitude" to area.latitude,
                "longitude" to area.longitude,
                "countryName" to (place?.countryName ?: "Not found"),
                "locality" to (place?.locality ?: "Not found"),
                // Earlier versions saved the street address, which every user could read
                "address" to null)
    }
}
