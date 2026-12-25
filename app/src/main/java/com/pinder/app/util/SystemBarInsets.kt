package com.pinder.app.util

import android.app.Activity
import android.app.Application
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Since Android 15 apps draw behind the system bars and the keyboard. This keeps the content of
 * every screen of the app between them, as it was before. Compose screens do it themselves.
 */
@RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
class SystemBarInsets : Application.ActivityLifecycleCallbacks {
    override fun onActivityPostCreated(activity: Activity, savedInstanceState: Bundle?) {
        // Libraries, e.g. full screen ads, take care of their own screens
        if (!activity.javaClass.name.startsWith("com.pinder.app.")) return
        val content = activity.findViewById<View>(android.R.id.content)
        if ((content as? ViewGroup)?.getChildAt(0) is ComposeView) return
        ViewCompat.setOnApplyWindowInsetsListener(content) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout() or WindowInsetsCompat.Type.ime())
            view.setPadding(insets.left, insets.top, insets.right, insets.bottom)
            WindowInsetsCompat.CONSUMED
        }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}

    override fun onActivityStarted(activity: Activity) {}

    override fun onActivityResumed(activity: Activity) {}

    override fun onActivityPaused(activity: Activity) {}

    override fun onActivityStopped(activity: Activity) {}

    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}

    override fun onActivityDestroyed(activity: Activity) {}
}
