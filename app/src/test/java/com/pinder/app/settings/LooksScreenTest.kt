package com.pinder.app.settings

import android.content.Context
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.pinder.app.ui.PinderTheme
import com.pinder.app.ui.look.Look
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class LooksScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun look_isChangedAndRemembered() {
        val viewModel = LooksViewModel(PhoneSettings(context))
        compose.setContent { viewModel.uiState.collectAsStateWithLifecycle().value.let { look -> PinderTheme(look) { LooksScreen(look, viewModel::choose, {}) } } }
        find(Look.DEFAULT).assertIsSelected()
        find(Look.MANGA).assertIsNotSelected().performClick()
        find(Look.MANGA).assertIsSelected()
        find(Look.DEFAULT).assertIsNotSelected()
        // As after starting the app again
        assertEquals(Look.MANGA, PhoneSettings(context).look.value)
    }

    @Test
    fun pictures_areNotReadAloud() {
        compose.setContent { PinderTheme { LooksScreen(Look.DEFAULT, {}, {}) } }
        compose.onAllNodesWithText("Discover").fetchSemanticsNodes().let { assertEquals(0, it.size) }
    }

    @Test
    fun allLooks_areOnTheList() {
        compose.setContent { PinderTheme { LooksScreen(Look.DEFAULT, {}, {}) } }
        assertEquals(10, Look.entries.count { it.isAnime })
        assertEquals(11, Look.entries.count { !it.isAnime })
        for (look in Look.entries) find(look).assertExists()
    }

    @Test
    fun unknownLook_isTheDefaultOne() {
        assertEquals(Look.DEFAULT, Look.named(null))
        assertEquals(Look.DEFAULT, Look.named("FROM_A_NEWER_VERSION"))
        assertEquals(Look.QUEST, Look.named("QUEST"))
    }

    private fun find(look: Look) = (hasText(context.getString(look.title)) and isSelectable()).let {
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(it)
        compose.onNode(it)
    }
}
