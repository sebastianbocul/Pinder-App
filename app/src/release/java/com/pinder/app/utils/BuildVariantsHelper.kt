package com.pinder.app.utils

import android.view.View

/** The release build has its own version of this file. */
object BuildVariantsHelper {
    /** Hides buttons that are only for testing. */
    @JvmStatic
    fun disableButton(button: View) {
        button.visibility = View.GONE
    }

    @JvmStatic
    fun disableButtonInDebug(button: View) {}

    /** For signing in to the local Firebase. */
    @JvmStatic
    fun showLayout(layout: View) {}
}
