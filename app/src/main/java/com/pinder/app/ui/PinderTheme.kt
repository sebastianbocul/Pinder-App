package com.pinder.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Based on the colours of the logo. */
internal val lightColors = lightColorScheme(
        primary = Color(0xFF713471),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFF6E1F4),
        onPrimaryContainer = Color(0xFF3A1239),
        secondary = Color(0xFFC21D25),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFF6E1F4),
        onSecondaryContainer = Color(0xFF3A1239),
        background = Color(0xFFFFFBFD),
        onBackground = Color(0xFF211A20),
        surface = Color(0xFFFFFBFD),
        onSurface = Color(0xFF211A20),
        surfaceVariant = Color(0xFFF1EAF0),
        onSurfaceVariant = Color(0xFF5B515A))

internal val darkColors = darkColorScheme(
        primary = Color(0xFFE9B3E6),
        onPrimary = Color(0xFF43123F),
        primaryContainer = Color(0xFF5A2559),
        onPrimaryContainer = Color(0xFFFFD7FA),
        secondary = Color(0xFFD93A42),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFF5A2559),
        onSecondaryContainer = Color(0xFFFFD7FA),
        background = Color(0xFF171216),
        onBackground = Color(0xFFEBDFE8),
        surface = Color(0xFF171216),
        onSurface = Color(0xFFEBDFE8),
        surfaceVariant = Color(0xFF2C252B),
        onSurfaceVariant = Color(0xFFD0C3CD),
        // Windows
        surfaceContainerHigh = Color(0xFF332B32))

/** Light or dark, as chosen in the settings of the app or set in the phone. */
@Composable
fun PinderTheme(isDark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) =
        MaterialTheme(colorScheme = if (isDark) darkColors else lightColors, content = content)
