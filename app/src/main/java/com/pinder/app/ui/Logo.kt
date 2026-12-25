package com.pinder.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import com.pinder.app.R

/** A title in the colours of the logo. */
@Composable
fun RainbowText(text: String, modifier: Modifier = Modifier) {
    val rainbow = Brush.linearGradient(listOf(Color(0xFFE0232B), Color(0xFFF4427E), colorResource(R.color.logo_purple), colorResource(R.color.logo_navy),
            Color(0xFF2299F8), Color(0xFF20B89C), Color(0xFF54C634), Color(0xFFFFC107)))
    Text(text, style = MaterialTheme.typography.displayMedium.copy(brush = rainbow, fontWeight = FontWeight.Bold), modifier = modifier)
}
