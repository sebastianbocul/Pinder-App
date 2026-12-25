package com.pinder.app.util

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

object LocationPermission {
    // Only the area is saved, so the exact location is not needed
    private const val PERMISSION = Manifest.permission.ACCESS_COARSE_LOCATION

    @JvmStatic
    fun isGranted(context: Context) =
            ContextCompat.checkSelfPermission(context, PERMISSION) == PackageManager.PERMISSION_GRANTED

    @JvmStatic
    fun request(activity: Activity) =
            ActivityCompat.requestPermissions(activity, arrayOf(PERMISSION), Constants.requestLocationPermission)
}
