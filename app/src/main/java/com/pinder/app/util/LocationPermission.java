package com.pinder.app.util;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class LocationPermission {
    // Only the area is saved, so the exact location is not needed
    private static final String PERMISSION = Manifest.permission.ACCESS_COARSE_LOCATION;

    public static boolean isGranted(Context context) {
        return ContextCompat.checkSelfPermission(context, PERMISSION) == PackageManager.PERMISSION_GRANTED;
    }

    public static void request(Activity activity) {
        ActivityCompat.requestPermissions(activity, new String[]{PERMISSION}, Constants.requestLocationPermission);
    }
}
