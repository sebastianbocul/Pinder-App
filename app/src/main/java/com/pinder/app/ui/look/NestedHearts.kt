package com.pinder.app.ui.look

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance

/** Colours of hearts in [Look.CLOSER], from the biggest one. The first colour is around all of them. */
internal object HeartColors {
    private val LIGHT = colors(0xFFF1E6, 0xFFD9C7, 0xFFB9A6, 0xFF8F82, 0xF25C5C)
    private val DARK = colors(0x260F18, 0x3A1622, 0x521C2D, 0x6C2338, 0x8A2B44)

    /** The moment when two people like each other looks the same in the light and in the dark. */
    val MATCH = colors(0xC9263F, 0xB51D36, 0xA0162D, 0xFF8F82)

    val current: List<Color>
        @Composable get() = if (MaterialTheme.colorScheme.background.luminance() > 0.5f) LIGHT else DARK

    private fun colors(vararg colors: Long) = colors.map { Color(0xFF000000 or it) }
}

/** Hearts one in another, like rings on water. @param widths of the hearts, from the biggest one */
internal fun DrawScope.nestedHearts(center: Offset, widths: List<Float>, colors: List<Color>) = widths.zip(colors) { width, color ->
    drawPath(Path().apply { addHeart(Rect(center - Offset(width / 2, width / 2), Size(width, width))) }, color)
}
