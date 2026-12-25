package com.pinder.app.ui.look

import android.graphics.Typeface
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em

private fun device(name: String, weight: FontWeight = FontWeight.Normal) = FontFamily(Font(DeviceFontFamilyName(name), weight))
private val handwriting by lazy { FontFamily(Typeface.create("cursive", Typeface.BOLD)) }
private val casual by lazy { FontFamily(Typeface.create("casual", Typeface.BOLD)) }
private val condensed by lazy { device("sans-serif-condensed", FontWeight.Bold) }
private val smallCapitals by lazy { device("sans-serif-smallcaps") }

/**
 * Only fonts which every phone has, so nothing is downloaded and every language works.
 *
 * @param title for titles and names of people, found when it is needed. Longer texts are always in an easy font
 * @param isCapitals whether titles are written in capital letters
 * @param size how much bigger titles are than in Material, for fonts with small letters
 */
enum class Fonts(private val title: () -> FontFamily, private val weight: FontWeight, private val body: FontFamily = FontFamily.Default,
                 val isCapitals: Boolean = false, private val spacing: TextUnit = TextUnit.Unspecified, private val style: FontStyle = FontStyle.Normal,
                 private val size: Float = 1f) {
    SANS({ FontFamily.SansSerif }, FontWeight.Bold),
    LIGHT({ FontFamily.SansSerif }, FontWeight.Light, spacing = 0.04.em),
    BLACK({ FontFamily.SansSerif }, FontWeight.Black),
    BLACK_CAPITALS({ FontFamily.SansSerif }, FontWeight.Black, isCapitals = true, spacing = (-0.02).em),
    ITALIC({ FontFamily.SansSerif }, FontWeight.Black, style = FontStyle.Italic, spacing = (-0.02).em),
    CONDENSED({ condensed }, FontWeight.Bold),
    CONDENSED_CAPITALS({ condensed }, FontWeight.Bold, isCapitals = true, spacing = 0.08.em),
    SERIF({ FontFamily.Serif }, FontWeight.Normal),
    SERIF_BLACK({ FontFamily.Serif }, FontWeight.Bold),
    SMALL_CAPITALS({ smallCapitals }, FontWeight.Normal, spacing = 0.03.em, size = 1.05f),
    HANDWRITING({ handwriting }, FontWeight.Bold, size = 1.2f),
    CASUAL({ casual }, FontWeight.Bold),
    MONOSPACE_CAPITALS({ FontFamily.Monospace }, FontWeight.Bold, FontFamily.Monospace, isCapitals = true, size = 0.9f);

    val typography: Typography
        get() = Typography().run {
            copy(displaySmall = displaySmall.title(), headlineMedium = headlineMedium.title(), headlineSmall = headlineSmall.title(),
                    titleLarge = titleLarge.title(), titleMedium = titleMedium.title(), titleSmall = titleSmall.title(), labelLarge = labelLarge.title(),
                    bodyLarge = bodyLarge.body(), bodyMedium = bodyMedium.body(), bodySmall = bodySmall.body(), labelMedium = labelMedium.body())
        }

    private fun TextStyle.title(): TextStyle = copy(fontFamily = title.invoke(), fontWeight = weight, fontStyle = style, fontSize = fontSize * size, lineHeight = lineHeight * size,
            letterSpacing = if (spacing == TextUnit.Unspecified) letterSpacing else spacing)

    /** A wide font needs smaller letters. */
    private fun TextStyle.body() = if (body == FontFamily.Default) this else copy(fontFamily = body, fontSize = fontSize * 0.92f, letterSpacing = 0.em)
}
