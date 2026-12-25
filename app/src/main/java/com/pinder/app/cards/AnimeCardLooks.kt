package com.pinder.app.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pinder.app.ui.look.LocalLook
import com.pinder.app.ui.look.LookShapes
import com.pinder.app.ui.look.ShapeIcon
import com.pinder.app.ui.look.ribbon

/** A photo in lace, and the name on a ribbon. */
@Composable
internal fun PetalsCard(card: Card, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(topStart = 120.dp, topEnd = 120.dp, bottomEnd = 30.dp, bottomStart = 30.dp)
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().padding(horizontal = 12.dp).padding(bottom = 96.dp).border(2.dp, colors.primary, shape).padding(6.dp).border(5.dp, colors.primaryContainer, shape).padding(5.dp).clip(shape)) {
            CardPhotos(card, onOpen)
        }
        for ((x, y, size) in listOf(Triple(-0.94f, -0.84f, 44), Triple(0.96f, -0.7f, 34), Triple(0.88f, -0.92f, 22), Triple(-1f, 0.2f, 24))) {
            ShapeIcon(LookShapes.Flower, colors.primary, size.dp, Modifier.align(BiasAlignment(x, y)))
        }
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().opens(onOpen), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = gap) {
            LikesYou(card)
            Name(card, colors.onPrimary, modifier = Modifier.ribbon(colors.primary).padding(horizontal = 34.dp, vertical = 6.dp), align = TextAlign.Center)
            Distance(card, align = TextAlign.Center)
            About(card, align = TextAlign.Center)
        }
    }
}

/** A page with four panels and a speech bubble. */
@Composable
internal fun MangaCard(card: Card, onOpen: () -> Unit) {
    val ink = MaterialTheme.colorScheme.onBackground
    val paper = MaterialTheme.colorScheme.background
    val photo = card.images.lastOrNull() ?: card.profileImageUrl
    Column(Modifier.fillMaxSize().background(paper).border(3.dp, ink).padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f).fillMaxWidth().border(3.dp, ink).padding(3.dp)) {
            CardPhotos(card, onOpen)
            LikesYou(card, Modifier.align(Alignment.TopStart).padding(top = 18.dp).rotate(-4f))
        }
        Row(Modifier.height(150.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(0.42f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StillPhoto(photo, Modifier.weight(1f).fillMaxWidth().border(3.dp, ink), zoom = 2.3f, BiasAlignment(0f, -0.45f))
                StillPhoto(photo, Modifier.weight(1f).fillMaxWidth().border(3.dp, ink), zoom = 1.5f, BiasAlignment(0.4f, 0.4f))
            }
            Column(Modifier.weight(0.58f).fillMaxHeight().background(paper).border(3.dp, ink).opens(onOpen).padding(10.dp), verticalArrangement = Arrangement.Center) {
                Name(card, ink, MaterialTheme.typography.titleLarge)
                Distance(card, ink)
                About(card, ink, lines = 3)
            }
        }
    }
}

/** The photo is the scene, and the person speaks from the box at the bottom. */
@Composable
internal fun NovelCard(card: Card, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Box(Modifier.fillMaxSize().shadow(4.dp, shape).background(colors.surfaceVariant)) {
        CardPhotos(card, onOpen)
        LikesYou(card, Modifier.align(Alignment.TopEnd).padding(top = 22.dp, end = 14.dp))
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(10.dp).opens(onOpen)) {
            Column(Modifier.padding(top = 20.dp).fillMaxWidth().background(colors.background.copy(alpha = 0.92f), RoundedCornerShape(12.dp)).border(2.dp, colors.primary, RoundedCornerShape(12.dp))
                    .padding(start = 16.dp, end = 16.dp, top = 28.dp, bottom = 12.dp), verticalArrangement = gap) {
                About(card, lines = 3, style = MaterialTheme.typography.bodyLarge)
                Row {
                    Distance(card, colors.primary, Modifier.weight(1f))
                    Text("▼", color = colors.secondary)
                }
            }
            Name(card, colors.onPrimary, MaterialTheme.typography.titleLarge, Modifier.padding(start = 14.dp).background(colors.primary, RoundedCornerShape(8.dp)).padding(horizontal = 18.dp, vertical = 6.dp))
        }
    }
}

/** A photo in a locket shaped like a heart. */
@Composable
internal fun MagicCard(card: Card, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val gold = Brush.linearGradient(listOf(Color(0xFFFFE08A), Color(0xFFD79A2B), Color(0xFFFFF0B8)))
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(Modifier.aspectRatio(0.94f).background(gold, LookShapes.Heart).padding(12.dp).background(Color.White, LookShapes.Heart).padding(5.dp).clip(LookShapes.Heart)) { CardPhotos(card, onOpen) }
            for ((x, y, size) in listOf(Triple(-0.92f, 0.6f, 42), Triple(0.94f, 0.5f, 30), Triple(-0.7f, 0.95f, 22), Triple(0.72f, 0.92f, 48), Triple(0f, -0.98f, 34))) {
                ShapeIcon(LookShapes.Star, Color(0xFFF0B028), size.dp, Modifier.align(BiasAlignment(x, y)), tilt = x * 14)
            }
        }
        LikesYou(card)
        Column(Modifier.fillMaxWidth().opens(onOpen).padding(horizontal = 16.dp, vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Name(card, colors.primary, align = TextAlign.Center)
            Distance(card, align = TextAlign.Center)
            About(card, align = TextAlign.Center)
        }
    }
}

/** The person is seen through the screen of a machine. */
@Composable
internal fun PilotCard(card: Card, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val glow = Color(0xFF5FE3EE)
    val shape = LocalLook.current.panel
    Column(Modifier.fillMaxSize().clip(shape).background(Color(0xFF071315)).border(1.5.dp, glow, shape)) {
        Box(Modifier.weight(1f).drawWithContent {
            drawContent()
            var y = 0f
            while (y < size.height) {
                drawLine(Color.Black.copy(alpha = 0.10f), Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                y += 4.dp.toPx()
            }
            // Corners of the frame around the face
            val long = 34.dp.toPx()
            val left = size.width * 0.17f
            val top = size.height * 0.13f
            val right = size.width - left
            val bottom = size.height * 0.8f
            for ((x, side) in listOf(left to 1, right to -1)) for ((at, way) in listOf(top to 1, bottom to -1)) {
                drawLine(glow, Offset(x, at), Offset(x + long * side, at), 3.dp.toPx())
                drawLine(glow, Offset(x, at), Offset(x, at + long * way), 3.dp.toPx())
            }
        }) {
            CardPhotos(card, onOpen)
            LikesYou(card, Modifier.align(Alignment.BottomEnd).padding(14.dp))
        }
        Column(Modifier.fillMaxWidth().background(Color(0xFF0B2A2E)).opens(onOpen).padding(14.dp), verticalArrangement = gap) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Name(card, glow, modifier = Modifier.weight(1f))
                ShapeIcon(LookShapes.Heart, colors.secondary, 18.dp)
            }
            Distance(card, Color(0xFFFFB37A))
            About(card, Color(0xFFDDF3F2))
        }
    }
}

/** Shines like a rare card. */
@Composable
internal fun DeckCard(card: Card, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    val foil = Brush.linearGradient(listOf(Color(0xFFFFD25E), Color(0xFFFF9BC2), Color(0xFF9DB2FF), Color(0xFF8DEBD6), Color(0xFFFFE28A)))
    Column(Modifier.fillMaxSize().shadow(6.dp, shape).background(foil).padding(11.dp).clip(RoundedCornerShape(12.dp)).background(colors.background).padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth().background(colors.primary, RoundedCornerShape(8.dp)).opens(onOpen).padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            Name(card, colors.onPrimary, MaterialTheme.typography.titleLarge, Modifier.weight(1f))
            ShapeIcon(LookShapes.Heart, colors.onPrimary, 20.dp)
        }
        Box(Modifier.weight(1f).border(3.dp, foil, RoundedCornerShape(6.dp)).padding(3.dp)) {
            CardPhotos(card, onOpen)
            LikesYou(card, Modifier.align(Alignment.BottomCenter).padding(10.dp))
        }
        Column(Modifier.fillMaxWidth().background(colors.primaryContainer, RoundedCornerShape(8.dp)).opens(onOpen).padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = gap) {
            Distance(card, colors.onPrimaryContainer)
            About(card, colors.onPrimaryContainer)
        }
    }
}

/** Cut out with a white edge. */
@Composable
internal fun StickerCard(card: Card, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(64.dp)
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 74.dp).rotate(1.5f).shadow(5.dp, shape).background(Color.White, shape).padding(11.dp).clip(RoundedCornerShape(54.dp))) {
            CardPhotos(card, onOpen)
        }
        @Composable
        fun Sticker(modifier: Modifier, isHeart: Boolean, color: Color, size: Int, tilt: Float) = Box(modifier, contentAlignment = Alignment.Center) {
            val drawing = if (isHeart) LookShapes.Heart else LookShapes.Star
            ShapeIcon(drawing, Color.White, (size * 1.4f).dp, tilt = tilt)
            ShapeIcon(drawing, color, size.dp, tilt = tilt)
        }
        Sticker(Modifier.align(Alignment.TopStart), true, colors.secondary, 44, -14f)
        Sticker(Modifier.align(BiasAlignment(1f, -0.8f)), false, Color(0xFFFFC93C), 40, 12f)
        Sticker(Modifier.align(BiasAlignment(-1f, 0.4f)), false, Color(0xFF7FE0C3), 28, -8f)
        Column(Modifier.align(Alignment.BottomCenter).widthIn(min = 230.dp).rotate(-1.5f).shadow(4.dp, LocalLook.current.panel).background(colors.surfaceVariant).border(4.dp, Color.White, LocalLook.current.panel)
                .opens(onOpen).padding(horizontal = 22.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            LikesYou(card)
            Name(card, colors.primary, align = TextAlign.Center)
            Distance(card, align = TextAlign.Center)
            About(card, align = TextAlign.Center)
        }
    }
}

/** The end of a warm day by the sea. */
@Composable
internal fun CityCard(card: Card, onOpen: () -> Unit) {
    val pink = Color(0xFFFF5FB8)
    val blue = Color(0xFF39D6EE)
    Box(Modifier.fillMaxSize().shadow(5.dp, RoundedCornerShape(10.dp)).background(Brush.verticalGradient(listOf(Color(0xFF2A1558), Color(0xFFB02C86), Color(0xFFFF9A62))))) {
        Box(Modifier.fillMaxSize().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 118.dp)) {
            CardPhotos(card, onOpen)
            LikesYou(card, Modifier.align(Alignment.TopEnd).padding(top = 22.dp, end = 10.dp))
        }
        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().opens(onOpen).drawBehind {
            // Stripes of the setting sun
            for (stripe in 0..4) drawRect(pink.copy(alpha = 0.5f - stripe * 0.08f), Offset(0f, 34.dp.toPx() + stripe * 9.dp.toPx()), Size(size.width, (6 - stripe).dp.toPx()))
        }.padding(horizontal = 18.dp, vertical = 12.dp)) {
            Box {
                Name(card, blue, MaterialTheme.typography.displaySmall, Modifier.offset(3.dp, 3.dp).clearAndSetSemantics {})
                Name(card, Color.White, MaterialTheme.typography.displaySmall)
            }
            Distance(card, Color.White)
            About(card, Color.White)
        }
    }
}

/** A big paper lantern. */
@Composable
internal fun LanternCard(card: Card, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val wood = Color(0xFF2A1A16)
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(4.dp, 10.dp).background(wood))
        Box(Modifier.size(150.dp, 15.dp).background(wood, RoundedCornerShape(4.dp)))
        Box(Modifier.weight(1f).fillMaxWidth()) {
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFD63A27), Color(0xFFFFB347), Color(0xFFD63A27))), LookShapes.Lantern).padding(horizontal = 12.dp).clip(LookShapes.Lantern).drawWithContent {
                drawContent()
                // Ribs of the paper
                for (rib in listOf(1, 2, 8, 9)) drawLine(Color(0xFF7A1A10).copy(alpha = 0.16f), Offset(0f, size.height * rib / 10), Offset(size.width, size.height * rib / 10), 2.dp.toPx())
            }) { CardPhotos(card, onOpen) }
            LikesYou(card, Modifier.align(Alignment.BottomCenter).padding(12.dp))
        }
        Column(Modifier.fillMaxWidth(0.94f).background(wood, RoundedCornerShape(6.dp)).opens(onOpen).padding(horizontal = 18.dp, vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Name(card, Color(0xFFFFD27A), align = TextAlign.Center)
            Distance(card, Color.White, align = TextAlign.Center)
            About(card, Color.White, align = TextAlign.Center)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) { repeat(5) { Box(Modifier.size(3.dp, 14.dp).background(colors.primary)) } }
    }
}

/** A meeting with somebody new in an old game. */
@Composable
internal fun QuestCard(card: Card, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = LookShapes.pixel(5.dp)
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f).background(colors.onBackground, shape).padding(6.dp).background(colors.primaryContainer, shape).padding(6.dp).clip(shape)) {
            CardPhotos(card, onOpen)
            LikesYou(card, Modifier.align(Alignment.BottomStart).padding(12.dp))
        }
        Column(Modifier.fillMaxWidth().background(colors.onBackground, shape).padding(5.dp).background(colors.surfaceVariant, shape).opens(onOpen).padding(14.dp), verticalArrangement = gap) {
            Name(card, colors.primary, MaterialTheme.typography.titleLarge)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Distance(card, modifier = Modifier.weight(1f))
                repeat(3) { ShapeIcon(LookShapes.Heart, colors.secondary, 16.dp, Modifier.padding(start = 1.dp)) }
            }
            About(card)
        }
    }
}

private val gap = Arrangement.spacedBy(4.dp)
