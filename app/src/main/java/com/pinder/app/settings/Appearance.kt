package com.pinder.app.settings

import android.app.UiModeManager
import android.content.Context
import android.os.Build
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate
import com.pinder.app.R
import com.pinder.app.common.SharedPreferencesHelper

/** Whether the app is light or dark. The names are saved on the phone, so they cannot be changed. */
enum class Appearance(@param:StringRes val title: Int, private val appCompatMode: Int, private val systemMode: Int) {
    PHONE(R.string.appearance_phone, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM, UiModeManager.MODE_NIGHT_AUTO),
    LIGHT(R.string.appearance_light, AppCompatDelegate.MODE_NIGHT_NO, UiModeManager.MODE_NIGHT_NO),
    DARK(R.string.appearance_dark, AppCompatDelegate.MODE_NIGHT_YES, UiModeManager.MODE_NIGHT_YES);

    /** Also changes screens which are already open. */
    fun show(context: Context) {
        // Android 12 and newer also need it for the window shown while the app starts
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) context.getSystemService(UiModeManager::class.java).setApplicationNightMode(systemMode)
        else AppCompatDelegate.setDefaultNightMode(appCompatMode)
    }

    companion object {
        fun saved(context: Context) = entries.find { it.name == SharedPreferencesHelper.getAppearance(context) } ?: PHONE
    }
}
