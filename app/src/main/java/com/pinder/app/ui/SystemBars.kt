package com.pinder.app.ui

import android.content.res.Configuration
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge

/** The bars show the background of the screen, with icons that can be seen on it. Phones that have no dark icons get a dark bar. */
internal fun ComponentActivity.drawBehindSystemBars() {
    val isDark = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
    val style = if (isDark) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.argb(128, 0, 0, 0))
    enableEdgeToEdge(style, style)
}
