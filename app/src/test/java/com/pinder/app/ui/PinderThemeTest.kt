package com.pinder.app.ui

import android.content.Context
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.core.content.ContextCompat
import androidx.test.core.app.ApplicationProvider
import com.pinder.app.R
import com.pinder.app.ui.look.Look
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class PinderThemeTest {
    @get:Rule
    val compose = createComposeRule()

    private val allColors = Look.entries.flatMap { listOf(it.colors(isDark = false), it.colors(isDark = true)) }

    @Test
    @Config(qualifiers = "notnight")
    fun lightPhone_showsLightColors() = assertShown(isDark = false)

    @Test
    @Config(qualifiers = "night")
    fun darkPhone_showsDarkColors() = assertShown(isDark = true)

    @Test
    fun texts_canBeReadOnTheirBackgrounds() {
        for (colors in allColors) with(colors) {
            assertContrast(4.5, onPrimary, primary)
            assertContrast(4.5, onPrimaryContainer, primaryContainer)
            assertContrast(4.5, onSecondary, secondary)
            assertContrast(4.5, onSecondaryContainer, secondaryContainer)
            assertContrast(4.5, error, background)
            for (background in listOf(background, surface, surfaceVariant, surfaceContainerHigh)) {
                assertContrast(4.5, onSurface, background)
                assertContrast(4.5, onSurfaceVariant, background)
                assertContrast(4.5, primary, background)
            }
        }
    }

    @Test
    fun heart_canBeSeenOnTheBackground() {
        for (colors in allColors) assertContrast(3.0, colors.secondary, colors.background)
    }

    /** The window is seen for a moment before Compose draws in it, so it has to have the same colours. */
    private fun assertShown(isDark: Boolean) {
        val expected = Look.DEFAULT.colors(isDark)
        lateinit var shown: ColorScheme
        compose.setContent { PinderTheme { shown = MaterialTheme.colorScheme } }
        compose.runOnIdle {
            assertEquals(expected.background, shown.background)
            assertEquals(expected.primary, shown.primary)
        }
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals(expected.background.toArgb(), ContextCompat.getColor(context, R.color.background))
        assertEquals(expected.primary.toArgb(), ContextCompat.getColor(context, R.color.primary))
        assertEquals(!isDark, context.resources.getBoolean(R.bool.is_light))
    }

    /** As in the accessibility guidelines (WCAG): 4.5 for texts, 3 for icons. */
    private fun assertContrast(least: Double, first: Color, second: Color) {
        val (darker, lighter) = listOf(first.luminance(), second.luminance()).sorted()
        val contrast = (lighter + 0.05) / (darker + 0.05)
        assertTrue("$first on $second has only $contrast", contrast >= least)
    }
}
