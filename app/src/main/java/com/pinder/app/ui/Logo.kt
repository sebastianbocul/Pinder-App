package com.pinder.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

private val rainbow = Brush.linearGradient(listOf(0xFFE0232B, 0xFFF4427E, 0xFF713471, 0xFF213487, 0xFF2299F8, 0xFF20B89C, 0xFF54C634, 0xFFFFC107).map { Color(it) })

/** A title in the colours of the logo. */
@Composable
fun RainbowText(text: String, modifier: Modifier = Modifier) =
        Text(text, style = MaterialTheme.typography.displayMedium.copy(brush = rainbow, fontWeight = FontWeight.Bold), modifier = modifier)
