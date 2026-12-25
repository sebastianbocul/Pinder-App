package com.pinder.app.cards

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.pinder.app.R
import com.pinder.app.ui.Avatar
import com.pinder.app.ui.look.HeartColors
import com.pinder.app.ui.look.LookShapes
import com.pinder.app.ui.look.nestedHearts
import kotlin.math.roundToInt

// The main screen of Look.CLOSER: the closer somebody is, the closer to the middle of the heart

/** How many people are around the one in the middle. */
internal const val PEOPLE_AROUND = 4

private val NAME_LINE = 36.sp
private val LINE = 22.sp

/** Up to this distance the title says that somebody is close. In kilometres. */
private const val CLOSE = 10

/** Places for people around, from the closest to the middle. Fractions of [Middle.unit]. */
private val PLACES = listOf(Offset(-0.365f, 0.2f), Offset(0.365f, 0.24f), Offset(0.355f, -0.33f), Offset(-0.345f, -0.38f))

/**
 * Where the big heart is. Hearts behind it and people around it are drawn elsewhere, but they have to fit together.
 *
 * @param isLow whether everything about the person has to be next to the heart
 */
private class Middle(width: Dp, height: Dp, val isLow: Boolean) {
    /** The width, unless the place is too low. */
    val unit = min(width, height / 0.88f)
    val heart = unit * (if (isLow) 0.76f else 0.62f)
    val x = width / 2
    val y = height / 2

    /** Where the last heart behind the person ends. */
    val end = y + unit * LAST_HEART * 0.48f

    val hearts = listOf(2.2f, 1.7f, 1.2f, if (isLow) 0.92f else LAST_HEART).map { unit * it }

    private companion object {
        const val LAST_HEART = 0.76f
    }
}

/**
 * The place for the heart and the text under it, or next to it on a low screen. The text has the same place for everybody,
 * so that the heart does not jump between people.
 */
@Composable
private fun HeartAndText(text: @Composable (isLow: Boolean) -> Unit = {}, heart: @Composable (Middle) -> Unit) = BoxWithConstraints(Modifier.fillMaxSize()) {
    val isLow = maxHeight < 260.dp && maxWidth > maxHeight * 2
    // Bigger letters need more place
    val textHeight = with(LocalDensity.current) { NAME_LINE.toDp() + LINE.toDp() * 2 } + 18.dp

    @Composable
    fun Heart(modifier: Modifier) = BoxWithConstraints(modifier) { heart(Middle(maxWidth, maxHeight, isLow)) }
    if (isLow) Row {
        Heart(Modifier.weight(1f).fillMaxHeight())
        Box(Modifier.weight(1.4f).fillMaxHeight(), contentAlignment = Alignment.CenterStart) { text(true) }
    } else Column {
        Heart(Modifier.weight(1f).fillMaxWidth())
        Box(Modifier.height(textHeight)) { text(false) }
    }
}

/** Hearts one in another, up to the edges of the screen, also under the title and the system bar. */
@Composable
internal fun HeartsAround() = HeartAndText { middle ->
    val colors = HeartColors.current
    Box(Modifier.fillMaxSize().drawBehind {
        val far = 1000.dp.toPx()
        clipRect(-far, -far, size.width + far, size.height) {
            drawRect(colors.first(), Offset(-far, -far), size.copy(size.width + 2 * far, size.height + far))
            nestedHearts(Offset(middle.x.toPx(), middle.y.toPx()), middle.hearts.map { it.toPx() }, colors.drop(1))
        }
    })
}

/** Next people. The one who is tapped goes to the middle. @param alphaOfFirst of the next person, who goes to the middle while a card is swiped */
@Composable
internal fun PeopleAround(people: List<Card>, alphaOfFirst: () -> Float, onChoose: (Card) -> Unit) = HeartAndText { middle ->
    // They would cover a small heart
    if (middle.unit > 230.dp) people.sortedBy { it.distance }.zip(PLACES) { person, place ->
        key(person.userId) {
            // When somebody leaves, others come closer
            val x by animateDpAsState(middle.x + middle.unit * place.x, spring(stiffness = 200f), label = "x")
            val y by animateDpAsState(middle.y + middle.unit * place.y, spring(stiffness = 200f), label = "y")
            val size = (middle.unit * 0.16f).coerceIn(48.dp, 84.dp)
            // Bigger letters need more place
            val width = size + 24.dp * LocalDensity.current.fontScale
            val textHeight = with(LocalDensity.current) { LINE.toDp() } + 4.dp
            val description = stringResource(R.string.look_closer_person, person.name, person.distance.roundToInt())
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.offset(x - width / 2, y - size / 2).graphicsLayer { alpha = if (person == people.first()) alphaOfFirst() else 1f }
                    .size(width, size + textHeight)
                    .clip(RoundedCornerShape(24.dp)).clickable { onChoose(person) }
                    .clearAndSetSemantics {
                        contentDescription = description
                        role = Role.Button
                        onClick { onChoose(person); true }
                    }) {
                Box(Modifier.size(size).background(Color(0xFFFFF4E8), CircleShape).padding(4.dp)) { Avatar(person.profileImageUrl, size - 8.dp) }
                Text(stringResource(R.string.look_closer_distance, person.distance.roundToInt()), color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false)
            }
        }
    }
}

/** The person in the middle, without the hearts around, which stay when this one is swiped. */
@Composable
internal fun CloserCard(card: Card, onOpen: () -> Unit) = HeartAndText(text = { isLow -> CloserText(card, isLow, onOpen) }) { middle ->
    PhotoInHeart(card, middle, onOpen)
    if (!middle.isLow) Text(stringResource(R.string.cards_distance, card.distance.roundToInt()), color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center, modifier = Modifier.offset(y = middle.end).fillMaxWidth())
}

/** The next person, while the first one is moved. Two texts one on another could not be read, so there is only the photo. */
@Composable
internal fun NextCloserCard(card: Card) = HeartAndText { middle -> PhotoInHeart(card, middle, onOpen = {}) }

@Composable
private fun PhotoInHeart(card: Card, middle: Middle, onOpen: () -> Unit) =
        Box(Modifier.offset(middle.x - middle.heart / 2, middle.y - middle.heart / 2).size(middle.heart)) {
            Box(Modifier.fillMaxSize().clip(LookShapes.Heart).background(Color(0xFFFFF4E8))) { CardPhotos(card, onOpen, BiasAlignment(0f, 0.55f), marksWidth = 0.36f) }
            // Between the two halves of the heart
            if (!middle.isLow) LikesYou(card, Modifier.align(BiasAlignment(0f, -1.02f)))
        }

@Composable
private fun CloserText(card: Card, isLow: Boolean, onOpen: () -> Unit) = Column(Modifier.fillMaxWidth().opens(onOpen).padding(start = 4.dp, end = 4.dp, top = 12.dp)) {
    val colors = MaterialTheme.colorScheme
    if (isLow) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Distance(card, colors.onSurface)
        LikesYou(card)
    }
    Text(if (card.distance <= CLOSE) stringResource(R.string.look_closer_title, card.name) else card.name, color = colors.onSurface,
            style = MaterialTheme.typography.headlineMedium.copy(lineHeight = NAME_LINE), maxLines = 1, overflow = TextOverflow.Ellipsis)
    Text(listOf("${ageOf(card)}", card.tags.trim(), card.description).filter { it.isNotBlank() }.joinToString(" · "), color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = LINE), maxLines = 2, overflow = TextOverflow.Ellipsis)
}

/** Both people in one heart. */
@Composable
internal fun CloserMatch(match: Card, myPhoto: String, onWrite: () -> Unit, onClose: () -> Unit) {
    val hearts = HeartColors.MATCH
    BoxWithConstraints(Modifier.fillMaxSize().background(hearts.first()).drawBehind {
        nestedHearts(Offset(size.width / 2, size.height * 0.42f), listOf(1.85f, 1.36f).map { size.minDimension * it }, hearts.drop(1))
    }) {
        val widest = min(380.dp, maxHeight * 0.55f)
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(22.dp, Alignment.CenterVertically),
                modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp)) {
            Text(stringResource(R.string.look_closer_match), color = Color.White, style = MaterialTheme.typography.displaySmall, textAlign = TextAlign.Center)
            Box(Modifier.widthIn(max = widest).fillMaxWidth().aspectRatio(1f).background(hearts.last(), LookShapes.Heart).padding(16.dp)
                    .clip(LookShapes.Heart).background(Color(0xFFFFE3D2))) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (photo in listOf(myPhoto, match.profileImageUrl)) StillPhoto(photo, Modifier.weight(1f).fillMaxHeight(), zoom = 1f, Alignment.Center)
                }
            }
            Text(stringResource(R.string.new_match_details, match.name), color = Color.White, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Button(onClick = onWrite, shape = CircleShape, colors = ButtonDefaults.buttonColors(Color(0xFFFFF4E8), Color(0xFF4A0D22)), modifier = Modifier.fillMaxWidth().height(58.dp)) {
                Text(stringResource(R.string.new_match_write), style = MaterialTheme.typography.titleMedium)
            }
            TextButton(onClick = onClose, colors = ButtonDefaults.textButtonColors(contentColor = Color.White)) { Text(stringResource(R.string.new_match_close)) }
        }
    }
}
