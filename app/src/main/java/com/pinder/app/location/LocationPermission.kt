package com.pinder.app.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

object LocationPermission {
    // Only the area is saved, so the exact location is not needed
    const val PERMISSION = Manifest.permission.ACCESS_COARSE_LOCATION

    @JvmStatic
    fun isGranted(context: Context) =
            ContextCompat.checkSelfPermission(context, PERMISSION) == PackageManager.PERMISSION_GRANTED
}
