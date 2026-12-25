package com.pinder.app.login

import android.app.Activity
import android.content.Intent
import com.pinder.app.location.LocationPermission
import com.pinder.app.main.MainActivity

object StartScreen {
    /** Opens what a signed-in user sees first, without a way back to signing in. */
    @JvmStatic
    fun open(activity: Activity) {
        val screen = if (LocationPermission.isGranted(activity)) MainActivity::class.java else RequestLocationPermissionActivity::class.java
        val intent = Intent(activity, screen)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        activity.startActivity(intent)
    }
}
