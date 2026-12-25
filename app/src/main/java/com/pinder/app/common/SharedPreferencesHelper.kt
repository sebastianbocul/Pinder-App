package com.pinder.app.common

import android.content.Context
import androidx.core.content.edit

/** What has to be known at once, without asking the database. */
object SharedPreferencesHelper {
    private const val PROFILE_PICTURE = "MY_PROFILE_IMAGE"
    private const val APPEARANCE = "APPEARANCE"
    private const val LOOK = "LOOK"
    private const val ASKED_ABOUT_NOTIFICATIONS = "ASKED_ABOUT_NOTIFICATIONS"

    @JvmStatic
    fun setCurrentProfilePicture(context: Context, address: String) = context.preferences().edit { putString(PROFILE_PICTURE, address) }

    /** "default" when there is no picture. */
    @JvmStatic
    fun getCurrentProfilePicture(context: Context): String = context.preferences().getString(PROFILE_PICTURE, null) ?: "default"

    fun setAppearance(context: Context, name: String) = context.preferences().edit { putString(APPEARANCE, name) }

    /** null when it was never chosen. */
    fun getAppearance(context: Context): String? = context.preferences().getString(APPEARANCE, null)

    fun setLook(context: Context, name: String) = context.preferences().edit { putString(LOOK, name) }

    /** null when it was never chosen. */
    fun getLook(context: Context): String? = context.preferences().getString(LOOK, null)

    fun setAskedAboutNotifications(context: Context) = context.preferences().edit { putBoolean(ASKED_ABOUT_NOTIFICATIONS, true) }

    /** The question is shown only once. Later notifications can be turned on in the settings. */
    fun wasAskedAboutNotifications(context: Context) = context.preferences().getBoolean(ASKED_ABOUT_NOTIFICATIONS, false)

    private fun Context.preferences() = getSharedPreferences("SP_USER", Context.MODE_PRIVATE)
}
