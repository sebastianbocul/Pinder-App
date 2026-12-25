package com.pinder.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.pinder.app.ui.look.LocalLook
import com.pinder.app.ui.look.Look

/**
 * @param look one of the looks chosen in the settings
 * @param isDark as chosen in the settings of the app or set in the phone
 */
@Composable
fun PinderTheme(look: Look = Look.DEFAULT, isDark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = remember(look, isDark) { look.colors(isDark) }
    val typography = remember(look) { look.fonts.typography }
    val shapes = remember(look) { look.shapes }
    CompositionLocalProvider(LocalLook provides look) {
        MaterialTheme(colorScheme = colors, typography = typography, shapes = shapes, content = content)
    }
}
