package com.pinder.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Based on the colours of the logo. */
private val colors = lightColorScheme(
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

/** Light only, because the screens that are not in Compose yet have no dark version. */
@Composable
fun PinderTheme(content: @Composable () -> Unit) = MaterialTheme(colorScheme = colors, content = content)
