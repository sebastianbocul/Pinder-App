package com.pinder.app.ui.look

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val LocalIsOnBackdrop = compositionLocalOf { false }

/** The whole screen with the background of the look. Parts of a screen, like tabs, may use it too: the background is drawn once. */
@Composable
fun LookScreen(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val look = LocalLook.current
    val colors = MaterialTheme.colorScheme
    if (LocalIsOnBackdrop.current) return Box(modifier.fillMaxSize(), content = content)
    Surface(color = colors.background, contentColor = colors.onBackground, modifier = modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalIsOnBackdrop provides true) {
            Box(Modifier.drawBehind { drawBackdrop(look, colors) }, content = content)
        }
    }
}

/** For windows over the screen, which have their own background. */
@Composable
fun NewLookScreen(content: @Composable BoxScope.() -> Unit) = CompositionLocalProvider(LocalIsOnBackdrop provides false) { LookScreen(content = content) }

/** Some looks write titles in capital letters. Screen readers get the text the way it is. */
@Composable
fun inLook(text: String) = if (LocalLook.current.fonts.isCapitals) text.uppercase() else text

/** A title of a screen. */
@Composable
fun LookTitle(text: String, modifier: Modifier = Modifier, style: TextStyle = MaterialTheme.typography.headlineMedium) {
    val colors = MaterialTheme.colorScheme
    val title = inLook(text)

    @Composable
    fun Title(color: Color, modifier: Modifier = Modifier) = Text(title, modifier, color, style = style, maxLines = 2, overflow = TextOverflow.Ellipsis)
    Box(modifier) {
        when (LocalLook.current.heading) {
            Heading.PLAIN -> Title(colors.primary)
            Heading.INK -> Title(colors.onBackground)
            Heading.SIGN -> Title(colors.onPrimary, Modifier.background(colors.primary, LocalLook.current.button).padding(horizontal = 14.dp, vertical = 4.dp))
            Heading.UNDERLINE -> Title(colors.primary, Modifier.drawBehind {
                for (y in listOf(size.height, size.height + 3.dp.toPx())) drawLine(colors.secondary, Offset(0f, y), Offset(size.width, y), 1.5.dp.toPx())
            })
            Heading.MARKER -> Title(colors.onPrimaryContainer, Modifier.drawBehind {
                drawRect(colors.primaryContainer, Offset(-6.dp.toPx(), size.height * 0.3f), Size(size.width + 12.dp.toPx(), size.height * 0.6f))
            })
            Heading.BRACKETS -> Title(colors.primary, Modifier.drawBehind {
                val long = 7.dp.toPx()
                for ((x, side) in listOf(1.dp.toPx() to 1, size.width - 1.dp.toPx() to -1)) {
                    drawLine(colors.secondary, Offset(x, 0f), Offset(x, size.height), 2.dp.toPx())
                    for (y in listOf(0f, size.height)) drawLine(colors.secondary, Offset(x, y), Offset(x + long * side, y), 2.dp.toPx())
                }
            }.padding(horizontal = 11.dp))
            Heading.RIBBON -> Title(colors.onSecondary, Modifier.ribbon(colors.secondary).padding(horizontal = 22.dp, vertical = 3.dp))
            Heading.SHADOW -> {
                Text(title, Modifier.offset(2.5.dp, 2.5.dp).clearAndSetSemantics {}, colors.secondary.copy(alpha = 0.45f), style = style, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Title(colors.primary)
            }
        }
    }
}

/** A strip with cut ends. */
fun Modifier.ribbon(color: Color) = drawWithCache {
    val cut = 10.dp.toPx()
    val path = Path().apply {
        lineTo(size.width, 0f)
        lineTo(size.width - cut, size.height / 2)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        lineTo(cut, size.height / 2)
        close()
    }
    onDrawBehind { drawPath(path, color) }
}

/** The most important button on the screen. */
@Composable
fun LookButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable RowScope.() -> Unit) =
        Button(onClick, modifier.heightIn(min = 52.dp), enabled, shape = LocalLook.current.button, border = frame(MaterialTheme.colorScheme.onBackground).takeIf { LocalLook.current.hasInk },
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 11.dp), content = content)

@Composable
fun LookOutlinedButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable RowScope.() -> Unit) =
        OutlinedButton(onClick, modifier.heightIn(min = 52.dp), enabled, shape = LocalLook.current.button,
                colors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.8f)),
                border = BorderStroke(LocalLook.current.frame.coerceAtLeast(1.dp), if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 11.dp), content = content)

/** Text fields hide the drawings behind them, because texts are easier to read this way. */
@Composable
fun lookFieldColors() = with(MaterialTheme.colorScheme) {
    OutlinedTextFieldDefaults.colors(focusedContainerColor = background, unfocusedContainerColor = background, disabledContainerColor = background, errorContainerColor = background)
}

/** Looks drawn with thick, dark lines. */
internal val Look.hasInk get() = this == Look.MANGA || this == Look.QUEST

/** A line around something, or null in looks without lines. */
@Composable
fun frame(color: Color = MaterialTheme.colorScheme.primary): BorderStroke? =
        LocalLook.current.frame.takeIf { it > 0.dp }?.let { BorderStroke(it, if (LocalLook.current.hasInk) MaterialTheme.colorScheme.onBackground else color) }

/** A piece of paper, a ticket, or whatever things lie on in this look. */
@Composable
fun LookPanel(modifier: Modifier = Modifier, shape: Shape = LocalLook.current.panel, color: Color = MaterialTheme.colorScheme.surfaceVariant,
              contentColor: Color = MaterialTheme.colorScheme.onSurface, content: @Composable () -> Unit) =
        Surface(modifier, shape, color, contentColor, border = frame(), content = content)

/** A small drawing made of a shape, for example a heart. */
@Composable
fun ShapeIcon(shape: Shape, color: Color, size: Dp, modifier: Modifier = Modifier, tilt: Float = 0f) =
        Box(modifier.size(size).rotate(tilt).background(color, shape))

/** Puts a line of the look around something with this [shape]. */
@Composable
fun Modifier.framed(shape: Shape, color: Color = MaterialTheme.colorScheme.primary): Modifier = frame(color)?.let { border(it, shape) } ?: this

/** The heart of the app, in the shape in which the look shows people. */
@Composable
fun Emblem(size: Dp, modifier: Modifier = Modifier) {
    val look = LocalLook.current
    val colors = MaterialTheme.colorScheme
    if (look == Look.CLOSER) {
        val hearts = HeartColors.current
        val middle = listOf(colors.primary, colors.onPrimary)
        return Box(modifier.size(size).drawBehind { nestedHearts(center, listOf(1f, 0.76f, 0.52f, 0.27f).map { this.size.width * it }, listOf(hearts[2], hearts[3]) + middle) })
    }
    // A heart in a heart would not be seen
    val shape = if (look.avatar == LookShapes.Heart) LookShapes.Scallop else look.avatar
    Box(modifier.size(size).background(colors.primary, shape).framed(shape, colors.secondary), contentAlignment = Alignment.Center) {
        ShapeIcon(LookShapes.Heart, colors.onPrimary, size * 0.46f)
    }
}

/** @param isLast whether it is the last of a few messages in a row, which has a tail in some looks */
fun Look.bubble(isMine: Boolean, isLast: Boolean): Shape = when (this) {
    Look.CLOSER -> RoundedCornerShape(22.dp)
    Look.POSTER, Look.BOOTH, Look.LETTERS, Look.SNAPSHOTS -> RoundedCornerShape(2.dp)
    Look.PILOT -> CutCornerShape(topStart = if (isMine) 10.dp else 0.dp, topEnd = if (isMine) 0.dp else 10.dp, bottomEnd = 0.dp, bottomStart = 0.dp)
    Look.CITY -> if (isMine) CutCornerShape(topStart = 12.dp) else CutCornerShape(topEnd = 12.dp)
    Look.QUEST -> LookShapes.pixel(3.dp)
    Look.CINEMA -> LookShapes.ticket(5.dp, 0.5f)
    else -> {
        val round = if (this == Look.NOVEL || this == Look.DECK || this == Look.FESTIVAL) 10.dp else 20.dp
        val tail = if (isLast) 3.dp else round
        RoundedCornerShape(round, round, bottomEnd = if (isMine) tail else round, bottomStart = if (isMine) round else tail)
    }
}
