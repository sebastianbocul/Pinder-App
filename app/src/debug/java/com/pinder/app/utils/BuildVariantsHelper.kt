package com.pinder.app.utils

import android.view.View

/** The debug build has its own version of this file. */
object BuildVariantsHelper {
    /** Hides buttons that are only for testing. */
    @JvmStatic
    fun disableButton(button: View) {}

    @JvmStatic
    fun disableButtonInDebug(button: View) {
        button.visibility = View.GONE
    }

    /** For signing in to the local Firebase. */
    @JvmStatic
    fun showLayout(layout: View) {
        layout.visibility = View.VISIBLE
    }
}
