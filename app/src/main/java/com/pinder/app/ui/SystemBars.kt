package com.pinder.app.ui

import android.content.res.Configuration
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat

/** The bars show the background of the screen, with icons that can be seen on it. Phones that have no dark icons get a dark bar. */
internal fun ComponentActivity.drawBehindSystemBars() {
    val isDark = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
    val style = if (isDark) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.argb(128, 0, 0, 0))
    enableEdgeToEdge(style, style)
}

/** The same for a [androidx.compose.ui.window.Dialog] which covers the whole screen. @param background what is under the bars */
@Composable
internal fun DrawBehindSystemBars(background: ComposeColor = MaterialTheme.colorScheme.background) {
    val view = LocalView.current
    val isLight = background.luminance() > 0.5f
    SideEffect {
        val window = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
        window.setDimAmount(0f)
        WindowCompat.getInsetsController(window, view).run {
            isAppearanceLightStatusBars = isLight
            isAppearanceLightNavigationBars = isLight
        }
    }
}
