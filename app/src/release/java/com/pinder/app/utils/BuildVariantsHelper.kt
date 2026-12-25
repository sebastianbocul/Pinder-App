package com.pinder.app.utils

import android.view.View

/** The release build has its own version of this file. */
object BuildVariantsHelper {
    const val IS_DEBUG = false

    /** Hides buttons that are only for testing. */
    @JvmStatic
    fun disableButton(button: View) {
        button.visibility = View.GONE
    }

    /** For signing in to the local Firebase. */
    @JvmStatic
    fun showLayout(layout: View) {}
}
