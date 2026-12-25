package com.pinder.app.settings

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.R
import com.pinder.app.cards.Card
import com.pinder.app.cards.CardsScreen
import com.pinder.app.cards.CardsUiState
import com.pinder.app.common.Resource.Status
import com.pinder.app.main.MainScreen
import com.pinder.app.main.Tab
import com.pinder.app.tags.Preferences
import com.pinder.app.ui.PinderTheme
import com.pinder.app.ui.ScreenWithBack
import com.pinder.app.ui.look.Look
import com.pinder.app.ui.look.LookTitle
import com.pinder.app.ui.look.NewLookScreen

@Composable
fun LooksRoute(onBack: () -> Unit, viewModel: LooksViewModel = hiltViewModel()) {
    val chosen by viewModel.uiState.collectAsStateWithLifecycle()
    LooksScreen(chosen, viewModel::choose, onBack)
}

/** Small pictures of the main screen in every look. The chosen one is used at once. */
@Composable
fun LooksScreen(chosen: Look, onChoose: (Look) -> Unit, onBack: () -> Unit) = ScreenWithBack(stringResource(R.string.settings_look), onBack) {
    val (anime, everyday) = Look.entries.partition { it.isAnime }
    LazyVerticalGrid(GridCells.Adaptive(150.dp), contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
        looks(R.string.looks_everyday, everyday, chosen, onChoose)
        looks(R.string.looks_anime, anime, chosen, onChoose)
    }
}

private fun LazyGridScope.looks(title: Int, looks: List<Look>, chosen: Look, onChoose: (Look) -> Unit) {
    item(span = { GridItemSpan(maxLineSpan) }) { LookTitle(stringResource(title), style = MaterialTheme.typography.titleLarge) }
    items(looks, key = { it.name }) { Tile(it, isChosen = it == chosen, onChoose = { onChoose(it) }) }
}

@Composable
private fun Tile(look: Look, isChosen: Boolean, onChoose: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.clip(shape).selectable(isChosen, role = Role.RadioButton, onClick = onChoose).padding(4.dp)) {
        Box(Modifier.fillMaxWidth().aspectRatio(0.52f).border(if (isChosen) 5.dp else 1.dp, if (isChosen) colors.primary else colors.outlineVariant, shape)
                .padding(if (isChosen) 5.dp else 1.dp).clip(RoundedCornerShape(12.dp)).clearAndSetSemantics {}) {
            SmallApp(look)
            // Lies over the small app, so that its buttons are not pressed instead of this tile
            Box(Modifier.matchParentSize().pointerInput(Unit) {})
        }
        Text(stringResource(look.title), style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
    }
}

/** The real main screen, only smaller. */
@Composable
private fun SmallApp(look: Look) {
    val density = LocalDensity.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    CompositionLocalProvider(LocalDensity provides Density(density.density * 0.42f, 1f)) {
        PinderTheme(look, isDark) {
            val person = Card("", stringResource(R.string.looks_person), "default", emptyList(), "", "01/01/1998", "", emptyMap(), 3.0, "", false, "")
            NewLookScreen { MainScreen(Tab.CARDS, onOpen = {}) { CardsScreen(CardsUiState(Status.SUCCESS, listOf(person), Preferences()), null, { _, _ -> }, {}, {}, {}) } }
        }
    }
}

@Preview
@Composable
private fun LooksPreview() = PinderTheme { LooksScreen(Look.DEFAULT, {}, {}) }
