package com.pinder.app.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.util.Log
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import java.io.IOException
import java.util.Locale

/** Where the phone is, already rounded to the area. */
class DeviceLocation(private val context: Context) {
    fun interface OnLocation {
        /**
         * @param area  null when the location is unknown or not allowed
         * @param place null when the name of the place could not be found
         */
        fun onLocation(area: LatLng?, place: Address?)
    }

    @SuppressLint("MissingPermission") // Checked in LocationPermission, where lint does not look
    fun getLastLocation(onLocation: OnLocation) {
        if (!LocationPermission.isGranted(context)) {
            onLocation.onLocation(null, null)
            return
        }
        LocationServices.getFusedLocationProviderClient(context).lastLocation.addOnCompleteListener { task ->
            val location: Location? = if (task.isSuccessful) task.result else null
            if (location == null) {
                onLocation.onLocation(null, null)
            } else {
                onLocation.onLocation(ApproximateLocation.round(location.latitude, location.longitude), findPlace(location))
            }
        }
    }

    @Suppress("DEPRECATION") // The replacement needs Android 13
    private fun findPlace(location: Location): Address? = try {
        Geocoder(context, Locale.getDefault()).getFromLocation(location.latitude, location.longitude, 1)?.firstOrNull()
    } catch (e: IOException) {
        Log.w(TAG, "findPlace: ", e)
        null
    }

    private companion object {
        const val TAG = "DeviceLocation"
    }
}
