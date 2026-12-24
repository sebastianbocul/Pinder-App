package com.pinder.app.util;

import android.app.Activity;
import android.content.Intent;

import com.pinder.app.MainFragmentManager;
import com.pinder.app.RequestLocationPermissionActivity;

public class StartScreen {
    /**
     * Opens what a signed-in user sees first, without a way back to signing in.
     */
    public static void open(Activity activity) {
        Class<?> screen = LocationPermission.isGranted(activity) ? MainFragmentManager.class : RequestLocationPermissionActivity.class;
        Intent intent = new Intent(activity, screen);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        activity.startActivity(intent);
    }
}
