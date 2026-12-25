package com.pinder.app.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable2D
import androidx.compose.foundation.gestures.rememberDraggable2DState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import com.pinder.app.R
import com.pinder.app.common.Resource.Status
import com.pinder.app.ui.Avatar
import com.pinder.app.ui.DrawBehindSystemBars
import com.pinder.app.ui.PinderTheme
import com.pinder.app.ui.look.AnswerButtons
import com.pinder.app.ui.look.Emblem
import com.pinder.app.ui.look.HeartColors
import com.pinder.app.ui.look.LocalLook
import com.pinder.app.ui.look.Look
import com.pinder.app.ui.look.LookButton
import com.pinder.app.ui.look.LookPanel
import com.pinder.app.ui.look.LookScreen
import com.pinder.app.ui.look.LookShapes
import com.pinder.app.ui.look.LookTitle
import com.pinder.app.ui.look.NewLookScreen
import com.pinder.app.ui.look.ShapeIcon
import com.pinder.app.ui.look.inLook
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** An answer given somewhere else, for which the card still has to fly away. */
data class Answer(val userId: String, val isLiked: Boolean, val isBlocked: Boolean = false)

@Composable
fun CardsScreen(state: CardsUiState, answerFromProfile: Answer?, onAnswer: (Card, Boolean) -> Unit,
                onOpenProfile: (Card) -> Unit, onOpenPreferences: () -> Unit, onSearchAgain: () -> Unit, onUndo: () -> Unit = {}) {
    LookScreen {
        Column {
            Header(canUndo = state.disliked != null, onUndo, canChoose = state.preferences != null, onOpenPreferences)
            Content(state, answerFromProfile, onAnswer, onOpenProfile, onOpenPreferences, onSearchAgain)
        }
    }
}

@Composable
private fun Header(canUndo: Boolean, onUndo: () -> Unit, canChoose: Boolean, onOpenPreferences: () -> Unit) =
        // Over the hearts of Look.CLOSER, which are bigger than their place
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.zIndex(1f).padding(start = 16.dp, end = 4.dp, top = 4.dp)) {
            LookTitle(stringResource(R.string.login_logo))
            Spacer(Modifier.weight(1f))
            if (canUndo) IconButton(onClick = onUndo) { Icon(painterResource(R.drawable.ic_undo), stringResource(R.string.cards_undo)) }
            IconButton(onClick = onOpenPreferences, enabled = canChoose) { Icon(painterResource(R.drawable.ic_preferences), stringResource(R.string.preferences)) }
        }

@Composable
private fun Content(state: CardsUiState, answerFromProfile: Answer?, onAnswer: (Card, Boolean) -> Unit,
                    onOpenProfile: (Card) -> Unit, onOpenPreferences: () -> Unit, onSearchAgain: () -> Unit) {
    when {
        state.status == Status.LOADING -> Centered { CircularProgressIndicator() }
        state.cards.isNotEmpty() -> Cards(state.cards, answerFromProfile, onAnswer, onOpenProfile)
        state.status == Status.ERROR -> Centered {
            Emblem(120.dp)
            Hint(stringResource(R.string.cards_error))
            LookButton(onClick = onSearchAgain) { Text(stringResource(R.string.cards_search_again)) }
        }
        else -> Centered {
            Emblem(120.dp)
            Hint(stringResource(R.string.cards_empty))
            LookButton(onClick = onSearchAgain) { Text(stringResource(R.string.cards_search_again)) }
            TextButton(onClick = onOpenPreferences) { Text(stringResource(R.string.cards_open_preferences)) }
        }
    }
}

@Composable
private fun Cards(cards: List<Card>, answerFromProfile: Answer?, onAnswer: (Card, Boolean) -> Unit, onOpenProfile: (Card) -> Unit) {
    // Only in looks which show also next people
    var chosen by rememberSaveable(cards.first().userId) { mutableStateOf<String?>(null) }
    val top = cards.find { it.userId == chosen } ?: cards.first()
    val next = cards.filter { it != top }
    val isCloser = LocalLook.current == Look.CLOSER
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
            if (isCloser) HeartsAround()
            // The next card appears when the first one is moved: some looks have cards with holes
            for (card in listOfNotNull(next.firstOrNull(), top)) key(card.userId) {
                if (card == top) {
                    SwipeableCard(card, swipe, onAnswer = { onAnswer(card, it) }, onClick = { onOpenProfile(card) })
                } else {
                    // Only a picture until its turn comes; screen readers skip it
                    val fading = Modifier.clearAndSetSemantics {}.graphicsLayer { alpha = abs(swipe.progress) }
                    if (isCloser) Box(fading) { NextCloserCard(card) } else CardContent(card, modifier = fading)
                }
            }
            if (isCloser) Box(Modifier.zIndex(1f)) { PeopleAround(next.take(PEOPLE_AROUND), alphaOfFirst = { 1 - abs(swipe.progress) }, onChoose = { chosen = it.userId }) }
        }
        AnswerButtons(Modifier.padding(top = 16.dp, bottom = 4.dp), ::answer)
    }
}

@Composable
private fun SwipeableCard(card: Card, swipe: SwipeState, onAnswer: (Boolean) -> Unit, onClick: () -> Unit) {
    val scope = rememberCoroutineScope()
    val drag = rememberDraggable2DState { change -> scope.launch { swipe.drag(change) } }
    // People around can be tapped, but a moved card is over them
    val isMoved by remember(swipe) { derivedStateOf { swipe.offset != Offset.Zero } }
    CardContent(card, onClick, Modifier
            .zIndex(if (isMoved) 2f else 0f)
            .graphicsLayer {
                translationX = swipe.offset.x
                translationY = swipe.offset.y
                rotationZ = swipe.offset.x / swipe.width * 15
            }
            .draggable2D(drag, onDragStopped = { velocity -> scope.launch { swipe.release(velocity)?.let(onAnswer) } })) {
        // People around stay at the sides
        val isCloser = LocalLook.current == Look.CLOSER
        Mark(isLiked = true, Modifier.align(if (isCloser) Alignment.Center else Alignment.TopStart).alpha(swipe.progress.coerceAtLeast(0f)))
        Mark(isLiked = false, Modifier.align(if (isCloser) Alignment.Center else Alignment.TopEnd).alpha((-swipe.progress).coerceAtLeast(0f)))
    }
}

/** Shows which answer the card is moved to. */
@Composable
private fun Mark(isLiked: Boolean, modifier: Modifier) {
    val look = LocalLook.current
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = modifier.padding(20.dp).rotate(if (isLiked) -8f else 8f).background(if (isLiked) colors.secondary else colors.surfaceVariant, look.button)
                    .padding(horizontal = 20.dp, vertical = 12.dp).clearAndSetSemantics {}) {
        if (isLiked) ShapeIcon(look.yesShape, colors.onSecondary, 24.dp)
        Text(inLook(stringResource(if (isLiked) look.yes else look.no)), color = if (isLiked) colors.onSecondary else colors.onSurface, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun CardContent(card: Card, onClick: () -> Unit = {}, modifier: Modifier = Modifier, marks: @Composable BoxScope.() -> Unit = {}) =
        Box(modifier.fillMaxSize()) {
            CardInLook(card, onClick)
            marks()
        }

/**
 * Tapping the right half shows the next photo, and the left half the previous one. The only photo opens the profile.
 *
 * @param marksAt where the marks of photos are, when the shape of the card would cut them off at the top
 */
@Composable
internal fun CardPhotos(card: Card, onOpenProfile: () -> Unit, marksAt: Alignment = Alignment.TopCenter, marksWidth: Float = 1f) {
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
        if (photos.size > 1) Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.align(marksAt).fillMaxWidth(marksWidth).padding(horizontal = 16.dp, vertical = 10.dp)) {
            repeat(photos.size) {
                Box(Modifier.weight(1f).height(4.dp).background(Color.White.copy(alpha = if (it == position) 1f else 0.4f), CircleShape))
            }
        }
    }
}

/** A photo which only decorates the card. @param zoom how much of the photo is cut off */
@Composable
internal fun StillPhoto(address: String, modifier: Modifier, zoom: Float, alignment: Alignment) {
    val placeholder = painterResource(R.drawable.ic_profile_hq)
    Box(modifier.clipToBounds()) {
        AsyncImage(model = address.takeIf { it != "default" }, contentDescription = null, placeholder = placeholder, error = placeholder, fallback = placeholder,
                contentScale = ContentScale.Crop, alignment = alignment, modifier = Modifier.fillMaxSize().graphicsLayer {
            scaleX = zoom
            scaleY = zoom
        })
    }
}

/**
 * Covers the whole screen, because it is the best moment in the app.
 *
 * @param myPhoto "default" when I have none
 */
@Composable
fun NewMatchScreen(match: Card, myPhoto: String, onWrite: () -> Unit, onClose: () -> Unit) =
        Dialog(onDismissRequest = onClose, DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
            if (LocalLook.current == Look.CLOSER) {
                DrawBehindSystemBars(HeartColors.MATCH.first())
                return@Dialog CloserMatch(match, myPhoto, onWrite, onClose)
            }
            DrawBehindSystemBars()
            NewLookScreen {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
                        modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(28.dp)) {
                    LookTitle(stringResource(R.string.new_match), style = MaterialTheme.typography.displaySmall)
                    Box(Modifier.height(230.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Avatar(myPhoto, 156.dp, Modifier.align(BiasAlignment(-0.75f, -1f)).rotate(-5f))
                        Avatar(match.profileImageUrl, 156.dp, Modifier.align(BiasAlignment(0.75f, 1f)).rotate(5f))
                        // Between them, over both pictures
                        Box(Modifier.size(76.dp).background(MaterialTheme.colorScheme.background, CircleShape), contentAlignment = Alignment.Center) {
                            ShapeIcon(LookShapes.Heart, MaterialTheme.colorScheme.secondary, 46.dp)
                        }
                    }
                    Hint(stringResource(R.string.new_match_details, match.name))
                    LookButton(onClick = onWrite, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.new_match_write)) }
                    TextButton(onClick = onClose) { Text(stringResource(R.string.new_match_close)) }
                }
            }
        }

@Composable
private fun Hint(text: String) = LookPanel {
    Text(text, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp))
}

@Composable
private fun Centered(content: @Composable () -> Unit) =
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(32.dp)) { content() }

@Preview
@Composable
private fun CardsPreview() = PinderTheme {
    CardsScreen(CardsUiState(Status.SUCCESS, listOf(Card("1", "Adam", "default", emptyList(), "Male", "01/01/1995", "#bike #music ",
            emptyMap(), 4.6, "", true, ""))), null, { _, _ -> }, {}, {}, {})
}
