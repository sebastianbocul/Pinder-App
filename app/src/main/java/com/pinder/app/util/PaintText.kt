package com.pinder.app.util

import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Shader
import android.widget.TextView

object PaintText {
    private val COLORS = listOf("#E0232B", "#F4427E", "#713471", "#213487", "#2299F8", "#20B89C", "#54C634", "#FFC107")

    @JvmStatic
    fun paintLogo(textView: TextView, text: String) {
        val colors = COLORS.map(Color::parseColor).toIntArray()
        textView.paint.shader = LinearGradient(0f, 0f, textView.paint.measureText(text), textView.textSize, colors, null, Shader.TileMode.CLAMP)
        textView.setTextColor(colors[0])
    }
}
