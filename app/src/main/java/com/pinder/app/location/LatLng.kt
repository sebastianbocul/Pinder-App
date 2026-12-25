package com.pinder.app.location

/** A place, in degrees. Google Maps has a class of the same name, but the app does not have to carry the whole library for it. */
data class LatLng(val latitude: Double, val longitude: Double)
