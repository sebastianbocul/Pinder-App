package com.pinder.app.location

import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.sin

object CalculateDistance {
    /** Distance between two places in kilometers. */
    @JvmStatic
    fun distance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val cosine = sin(Math.toRadians(lat1)) * sin(Math.toRadians(lat2)) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * cos(Math.toRadians(lon1 - lon2))
        // Rounding can give slightly more than 1 for the same place
        return Math.toDegrees(acos(cosine.coerceIn(-1.0, 1.0))) * 60 * 1.1515 * 1.609344
    }
}
