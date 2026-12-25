package com.pinder.app.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable2D
import androidx.compose.foundation.gestures.rememberDraggable2DState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.pinder.app.R
import com.pinder.app.common.Resource.Status
import com.pinder.app.common.StringDateToAge
import com.pinder.app.ui.AnswerButtons
import com.pinder.app.ui.Avatar
import com.pinder.app.ui.PinderTheme
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** An answer given somewhere else, for which the card still has to fly away. */
data class Answer(val userId: String, val isLiked: Boolean)

@Composable
fun CardsScreen(state: CardsUiState, answerFromProfile: Answer?, onAnswer: (Card, Boolean) -> Unit,
                onOpenProfile: (Card) -> Unit, onOpenPreferences: () -> Unit, onSearchAgain: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column {
            Header(canChoose = state.preferences != null, onOpenPreferences)
            Content(state, answerFromProfile, onAnswer, onOpenProfile, onOpenPreferences, onSearchAgain)
        }
    }
}

@Composable
private fun Header(canChoose: Boolean, onOpenPreferences: () -> Unit) =
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 4.dp)) {
            Text(stringResource(R.string.login_logo), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f))
            IconButton(onClick = onOpenPreferences, enabled = canChoose) { Icon(painterResource(R.drawable.ic_preferences), stringResource(R.string.preferences)) }
        }

@Composable
private fun Content(state: CardsUiState, answerFromProfile: Answer?, onAnswer: (Card, Boolean) -> Unit,
                    onOpenProfile: (Card) -> Unit, onOpenPreferences: () -> Unit, onSearchAgain: () -> Unit) {
    when {
        state.status == Status.LOADING -> Centered { CircularProgressIndicator() }
        state.cards.isNotEmpty() -> Cards(state.cards, answerFromProfile, onAnswer, onOpenProfile)
        state.status == Status.ERROR -> Centered {
            Hint(stringResource(R.string.cards_error))
            Button(onClick = onSearchAgain) { Text(stringResource(R.string.cards_search_again)) }
        }
        else -> Centered {
            Hint(stringResource(R.string.cards_empty))
            Button(onClick = onSearchAgain) { Text(stringResource(R.string.cards_search_again)) }
            TextButton(onClick = onOpenPreferences) { Text(stringResource(R.string.cards_open_preferences)) }
        }
    }
}

@Composable
private fun Cards(cards: List<Card>, answerFromProfile: Answer?, onAnswer: (Card, Boolean) -> Unit, onOpenProfile: (Card) -> Unit) {
    val top = cards.first()
    val swipe = remember(top.userId) { SwipeState() }
    val scope = rememberCoroutineScope()
    fun answer(isLiked: Boolean) {
        scope.launch { if (swipe.leave(toTheRight = isLiked)) onAnswer(top, isLiked) }
    }
    LaunchedEffect(answerFromProfile, top.userId) {
        if (answerFromProfile?.userId == top.userId) {
            // Lets this screen appear first
            delay(300)
            answer(answerFromProfile.isLiked)
        }
    }
    Column(Modifier.padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 12.dp)) {
        Box(Modifier.weight(1f).fillMaxWidth().onSizeChanged { swipe.width = it.width.toFloat() }) {
            // The next card is already waiting under the first one
            for (card in cards.take(2).asReversed()) key(card.userId) {
                if (card == top) {
                    SwipeableCard(card, swipe, onAnswer = { onAnswer(card, it) }, onClick = { onOpenProfile(card) })
                } else {
                    // Only a picture until its turn comes; screen readers skip it
                    CardContent(card, modifier = Modifier.clearAndSetSemantics {})
                }
            }
        }
        AnswerButtons(Modifier.padding(top = 16.dp, bottom = 4.dp), ::answer)
    }
}

@Composable
private fun SwipeableCard(card: Card, swipe: SwipeState, onAnswer: (Boolean) -> Unit, onClick: () -> Unit) {
    val scope = rememberCoroutineScope()
    val drag = rememberDraggable2DState { change -> scope.launch { swipe.drag(change) } }
    CardContent(card, onClick, Modifier
            .graphicsLayer {
                translationX = swipe.offset.x
                translationY = swipe.offset.y
                rotationZ = swipe.offset.x / swipe.width * 15
            }
            .draggable2D(drag, onDragStopped = { velocity -> scope.launch { swipe.release(velocity)?.let(onAnswer) } })) {
        Mark(R.drawable.ic_favorite, MaterialTheme.colorScheme.secondary, Modifier.align(Alignment.TopStart).alpha(swipe.progress.coerceAtLeast(0f)))
        Mark(R.drawable.ic_close_black_24dp, MaterialTheme.colorScheme.onSurfaceVariant, Modifier.align(Alignment.TopEnd).alpha((-swipe.progress).coerceAtLeast(0f)))
    }
}

/** Shows which answer the card is moved to. */
@Composable
private fun Mark(icon: Int, color: Color, modifier: Modifier) =
        Icon(painterResource(icon), null, tint = color,
                modifier = modifier.padding(20.dp).size(72.dp).background(MaterialTheme.colorScheme.background, CircleShape).padding(14.dp))

@Composable
private fun CardContent(card: Card, onClick: () -> Unit = {}, modifier: Modifier = Modifier,
                        marks: @Composable BoxScope.() -> Unit = {}) {
    Surface(shape = RoundedCornerShape(24.dp), shadowElevation = 3.dp, modifier = modifier.fillMaxSize()) {
        Box {
            CardPhotos(card, onClick)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth()
                            .clickable(onClickLabel = stringResource(R.string.chat_open_profile), onClick = onClick)
                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xD9000000))))
                            .padding(start = 20.dp, end = 20.dp, top = 56.dp, bottom = 20.dp)) {
                if (card.likesMe) LikesYou()
                val age = remember(card.dateOfBirth) { StringDateToAge().stringDateToAge(card.dateOfBirth) }
                Text("${card.name}, $age", color = Color.White, style = MaterialTheme.typography.headlineMedium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(stringResource(R.string.cards_distance, card.distance.roundToInt()), color = Color.White, style = MaterialTheme.typography.bodyLarge)
                // Empty while tags are switched off
                if (card.tags.isNotBlank()) Text(card.tags.trim(), color = Color.White, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            marks()
        }
    }
}

/** Tapping the right half shows the next photo, and the left half the previous one. The only photo opens the profile. */
@Composable
private fun CardPhotos(card: Card, onOpenProfile: () -> Unit) {
    val photos = remember(card) { card.images.ifEmpty { listOf(card.profileImageUrl) } }
    var position by rememberSaveable(card.userId) { mutableIntStateOf(0) }
    val nextPhoto = stringResource(R.string.cards_next_photo)
    fun move(by: Int) {
        position = (position + by).coerceIn(photos.indices)
    }
    Box(Modifier.fillMaxSize()
            .pointerInput(photos) {
                detectTapGestures { tapped -> if (photos.size == 1) onOpenProfile() else move(if (tapped.x < size.width / 2) -1 else 1) }
            }
            .semantics {
                if (photos.size > 1) customActions = listOf(CustomAccessibilityAction(nextPhoto) {
                    position = (position + 1) % photos.size
                    true
                })
            }) {
        val placeholder = painterResource(R.drawable.ic_profile_hq)
        AsyncImage(model = photos[position.coerceIn(photos.indices)].takeIf { it != "default" }, contentDescription = null,
                placeholder = placeholder, error = placeholder, fallback = placeholder,
                contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        if (photos.size > 1) Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
            repeat(photos.size) {
                Box(Modifier.weight(1f).height(4.dp).background(Color.White.copy(alpha = if (it == position) 1f else 0.4f), CircleShape))
            }
        }
    }
}

@Composable
private fun LikesYou() =
        Surface(color = MaterialTheme.colorScheme.secondary, shape = CircleShape) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                Icon(painterResource(R.drawable.ic_favorite), null, Modifier.size(16.dp))
                Text(stringResource(R.string.cards_likes_you), style = MaterialTheme.typography.labelLarge)
            }
        }

/** Covers the whole screen, because it is the best moment in the app. */
@Composable
fun NewMatchScreen(match: Card, onWrite: () -> Unit, onClose: () -> Unit) = Dialog(onDismissRequest = onClose, DialogProperties(usePlatformDefaultWidth = false)) {
    Surface(color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxSize()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(32.dp)) {
            Text(stringResource(R.string.new_match), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
            Avatar(match.profileImageUrl, 200.dp)
            Hint(stringResource(R.string.new_match_details, match.name))
            Button(onClick = onWrite, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.new_match_write)) }
            TextButton(onClick = onClose) { Text(stringResource(R.string.new_match_close)) }
        }
    }
}

@Composable
private fun Hint(text: String) =
        Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)

@Composable
private fun Centered(content: @Composable () -> Unit) =
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
                modifier = Modifier.fillMaxSize().padding(32.dp)) { content() }

@Preview
@Composable
private fun CardsPreview() = PinderTheme {
    CardsScreen(CardsUiState(Status.SUCCESS, listOf(Card("1", "Adam", "default", emptyList(), "Male", "01/01/1995", "#bike #music ",
            emptyMap(), 4.6, "", true, ""))), null, { _, _ -> }, {}, {}, {})
}
