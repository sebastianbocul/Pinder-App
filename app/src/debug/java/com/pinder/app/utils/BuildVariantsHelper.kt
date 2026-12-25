package com.pinder.app.utils

import android.view.View

/** The debug build has its own version of this file. */
object BuildVariantsHelper {
    const val IS_DEBUG = true

    /** Hides buttons that are only for testing. */
    @JvmStatic
    fun disableButton(button: View) {}

    /** For signing in to the local Firebase. */
    @JvmStatic
    fun showLayout(layout: View) {
        layout.visibility = View.VISIBLE
    }
}
