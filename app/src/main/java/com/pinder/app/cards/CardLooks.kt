package com.pinder.app.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pinder.app.R
import com.pinder.app.common.StringDateToAge
import com.pinder.app.ui.look.LocalLook
import com.pinder.app.ui.look.Look
import com.pinder.app.ui.look.LookShapes
import com.pinder.app.ui.look.ShapeIcon
import com.pinder.app.ui.look.inLook
import kotlin.math.roundToInt

/** One person, drawn in the way of the current look. Fills its place. */
@Composable
internal fun CardInLook(card: Card, onOpen: () -> Unit) = when (LocalLook.current) {
    Look.CLOSER -> CloserCard(card, onOpen)
    Look.LINE -> StationCard(card, onOpen)
    Look.BOOTH -> BoothCard(card, onOpen)
    Look.LETTERS -> LetterCard(card, onOpen)
    Look.BOUQUET -> BouquetCard(card, onOpen)
    Look.CINEMA -> TicketCard(card, onOpen)
    Look.TABLE -> TableCard(card, onOpen)
    Look.STARS -> MoonCard(card, onOpen)
    Look.POSTER -> PosterCard(card, onOpen)
    Look.WINDOWS -> WindowCard(card, onOpen)
    Look.SNAPSHOTS -> SnapshotCard(card, onOpen)
    Look.PETALS -> PetalsCard(card, onOpen)
    Look.MANGA -> MangaCard(card, onOpen)
    Look.NOVEL -> NovelCard(card, onOpen)
    Look.MAGIC -> MagicCard(card, onOpen)
    Look.PILOT -> PilotCard(card, onOpen)
    Look.DECK -> DeckCard(card, onOpen)
    Look.STICKERS -> StickerCard(card, onOpen)
    Look.CITY -> CityCard(card, onOpen)
    Look.FESTIVAL -> LanternCard(card, onOpen)
    Look.QUEST -> QuestCard(card, onOpen)
}

// ---------- Shared parts

@Composable
internal fun Modifier.opens(onOpen: () -> Unit) = clickable(onClickLabel = stringResource(R.string.chat_open_profile), onClick = onOpen)

@Composable
internal fun ageOf(card: Card) = remember(card.dateOfBirth) { StringDateToAge().stringDateToAge(card.dateOfBirth) }

@Composable
internal fun Name(card: Card, color: Color = MaterialTheme.colorScheme.onSurface, style: TextStyle = MaterialTheme.typography.headlineMedium,
                  modifier: Modifier = Modifier, align: TextAlign? = null) =
        Text(inLook("${card.name}, ${ageOf(card)}"), modifier, color, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = align)

@Composable
internal fun Distance(card: Card, color: Color = MaterialTheme.colorScheme.onSurfaceVariant, modifier: Modifier = Modifier, align: TextAlign? = null) =
        Text(stringResource(R.string.cards_distance, card.distance.roundToInt()), modifier, color, style = MaterialTheme.typography.bodyLarge, textAlign = align, maxLines = 1)

/** The beginning of what the person wrote about themselves, and shared tags, which are empty while tags are switched off. */
@Composable
internal fun About(card: Card, color: Color = MaterialTheme.colorScheme.onSurface, lines: Int = 2, style: TextStyle = MaterialTheme.typography.bodyMedium,
                   modifier: Modifier = Modifier, align: TextAlign? = null) {
    if (card.tags.isNotBlank()) Text(card.tags.trim(), modifier, color, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = align)
    if (card.description.isNotBlank()) Text(card.description, modifier, color, style = style, maxLines = lines, overflow = TextOverflow.Ellipsis, textAlign = align)
}

@Composable
internal fun LikesYou(card: Card, modifier: Modifier = Modifier) {
    if (!card.likesMe) return
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = modifier.background(colors.secondary, LocalLook.current.button).padding(horizontal = 14.dp, vertical = 6.dp)) {
        ShapeIcon(LocalLook.current.yesShape, colors.onSecondary, 14.dp)
        Text(stringResource(R.string.cards_likes_you), color = colors.onSecondary, style = MaterialTheme.typography.labelLarge)
    }
}

private val gap = Arrangement.spacedBy(4.dp)

// ---------- Everyday

/** The name of the station under a big photo, with the line going through it. */
@Composable
private fun StationCard(card: Card, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().shadow(3.dp, RoundedCornerShape(20.dp)).background(colors.surface)) {
        Box(Modifier.weight(1f)) {
            CardPhotos(card, onOpen)
            LikesYou(card, Modifier.align(Alignment.BottomStart).padding(16.dp))
        }
        Column(verticalArrangement = gap, modifier = Modifier.fillMaxWidth().opens(onOpen).drawBehind {
            val y = 17.dp.toPx()
            drawLine(colors.primary, Offset(0f, y), Offset(size.width, y), 8.dp.toPx())
            for (x in listOf(34.dp.toPx(), size.width - 34.dp.toPx())) {
                drawCircle(colors.surface, 10.dp.toPx(), Offset(x, y))
                drawCircle(if (x < size.width / 2) colors.primary else colors.secondary, 10.dp.toPx(), Offset(x, y), style = Stroke(5.dp.toPx()))
            }
        }.padding(start = 22.dp, end = 22.dp, top = 34.dp, bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Name(card, colors.primary, modifier = Modifier.weight(1f))
                Distance(card)
            }
            About(card)
        }
    }
}

/** A strip from a photo booth, with the rest of the photos at the side. */
@Composable
private fun BoothCard(card: Card, onOpen: () -> Unit) {
    val photos = card.images.ifEmpty { listOf(card.profileImageUrl) }
    val paper = Color(0xFFFDFBF7)
    val ink = Color(0xFF2B1414)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f).fillMaxHeight().shadow(4.dp).background(paper).padding(10.dp)) {
            Box(Modifier.weight(1f)) {
                CardPhotos(card, onOpen)
                LikesYou(card, Modifier.align(Alignment.BottomStart).padding(10.dp))
            }
            Column(Modifier.fillMaxWidth().opens(onOpen).padding(horizontal = 4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Name(card, ink, modifier = Modifier.weight(1f))
                    Distance(card, ink)
                }
                About(card, ink)
            }
        }
        // The same person in the next frames
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.width(74.dp).fillMaxHeight().shadow(4.dp).background(paper).padding(6.dp)) {
            repeat(4) { frame -> StillPhoto(photos[(frame + 1) % photos.size], Modifier.weight(1f).fillMaxWidth(), zoom = 1f + 0.35f * (frame % 3), BiasAlignment(0f, -0.6f + 0.25f * frame)) }
        }
    }
}

/** A photo with the edges of a stamp, stuck to a letter. */
@Composable
private fun LetterCard(card: Card, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().shadow(4.dp).background(colors.surfaceVariant).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.weight(1f)) {
            Box(Modifier.fillMaxSize().rotate(-1.2f).background(Color(0xFFFFFEFA), LookShapes.stamp(7.dp)).padding(13.dp)) { CardPhotos(card, onOpen) }
            // A postmark
            Box(contentAlignment = Alignment.Center, modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).size(88.dp).rotate(14f).drawBehind {
                drawCircle(Color(0xFFFFFEFA), alpha = 0.75f)
                for (radius in listOf(1f, 0.82f)) drawCircle(colors.secondary, size.width / 2 * radius, style = Stroke(2.dp.toPx()))
            }) { Text(stringResource(R.string.cards_distance, card.distance.roundToInt()), color = Color(0xFF9E2A21), style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center, modifier = Modifier.width(56.dp)) }
        }
        Column(Modifier.fillMaxWidth().opens(onOpen).drawBehind {
            for (line in 1..3) drawLine(colors.primary.copy(alpha = 0.25f), Offset(0f, size.height * line / 3), Offset(size.width, size.height * line / 3), 1.dp.toPx())
        }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Name(card, colors.primary, MaterialTheme.typography.headlineMedium, Modifier.weight(1f))
                LikesYou(card)
            }
            About(card, style = MaterialTheme.typography.titleMedium)
        }
    }
}

/** A photo in a round window, with flowers around it. */
@Composable
private fun BouquetCard(card: Card, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.weight(1f).padding(horizontal = 18.dp)) {
            Box(Modifier.fillMaxSize().border(3.dp, colors.primary, LookShapes.Arch).padding(9.dp).clip(LookShapes.Arch)) { CardPhotos(card, onOpen) }
            for ((x, y, size) in listOf(Triple(-1.06f, 1.02f, 74), Triple(-0.8f, 1.05f, 46), Triple(1.06f, 1.02f, 62), Triple(1.02f, 0.82f, 38))) {
                val pink = size > 45
                Box(Modifier.align(BiasAlignment(x, y)).size(size.dp), contentAlignment = Alignment.Center) {
                    ShapeIcon(LookShapes.Flower, if (pink) colors.secondary else colors.primaryContainer, size.dp)
                    ShapeIcon(CircleShape, if (pink) colors.primaryContainer else colors.secondary, (size * 0.24f).dp)
                }
            }
            LikesYou(card, Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp))
        }
        Column(Modifier.fillMaxWidth().opens(onOpen).padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Name(card, colors.primary, align = TextAlign.Center)
            Distance(card, align = TextAlign.Center)
            About(card, align = TextAlign.Center)
        }
    }
}

/** Torn off along the line of dots. */
@Composable
private fun TicketCard(card: Card, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = LookShapes.ticket(13.dp, 0.735f)
    Column(Modifier.fillMaxSize().shadow(4.dp, shape).background(colors.primary).drawWithContent {
        drawContent()
        val y = size.height * 0.735f
        drawLine(colors.onPrimary, Offset(20.dp.toPx(), y), Offset(size.width - 20.dp.toPx(), y), 3.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 8.dp.toPx())))
    }) {
        Box(Modifier.weight(0.735f).padding(12.dp).clip(RoundedCornerShape(8.dp))) {
            CardPhotos(card, onOpen)
            LikesYou(card, Modifier.align(Alignment.BottomStart).padding(12.dp))
        }
        Row(Modifier.weight(0.265f).fillMaxWidth().opens(onOpen).padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = gap) {
                Name(card, colors.onPrimary)
                Distance(card, colors.onPrimary)
                About(card, colors.onPrimary, lines = 1)
            }
            // A bar code
            Box(Modifier.width(46.dp).fillMaxHeight().padding(vertical = 4.dp).drawBehind {
                var y = 0f
                var step = 0
                while (y < size.height) {
                    val thick = listOf(3, 1, 2, 5, 1, 4, 2)[step++ % 7].dp.toPx()
                    drawRect(colors.onPrimary, Offset(0f, y), Size(size.width, thick.coerceAtMost(size.height - y)))
                    y += thick + 3.dp.toPx()
                }
            })
        }
    }
}

/** A plate between a fork and a knife, and the menu under it. */
@Composable
private fun TableCard(card: Card, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                for (isFork in listOf(true, false)) Box(Modifier.size(20.dp, 210.dp).drawBehind {
                    val silver = Color(0xFF8E8A86)
                    drawLine(silver, Offset(size.width / 2, size.height * 0.4f), Offset(size.width / 2, size.height), 8.dp.toPx(), StrokeCap.Round)
                    if (isFork) {
                        for (x in listOf(0.12f, 0.5f, 0.88f)) drawLine(silver, Offset(size.width * x, 0f), Offset(size.width * x, size.height * 0.24f), 3.dp.toPx(), StrokeCap.Round)
                        drawArc(silver, 0f, 180f, true, Offset(0f, size.height * 0.12f), Size(size.width, size.height * 0.24f))
                    } else drawOval(silver, Offset(size.width * 0.1f, 0f), Size(size.width * 0.8f, size.height * 0.52f))
                })
            }
            Box(Modifier.padding(horizontal = 26.dp).aspectRatio(1f, matchHeightConstraintsFirst = false).shadow(6.dp, CircleShape).background(Color(0xFFFFFEFB), CircleShape)
                    .padding(9.dp).border(1.5.dp, colors.secondary, CircleShape).padding(9.dp).clip(CircleShape)) { CardPhotos(card, onOpen) }
            LikesYou(card, Modifier.align(Alignment.BottomCenter))
        }
        Column(Modifier.fillMaxWidth().shadow(2.dp, LocalLook.current.panel).background(colors.surface).border(1.dp, colors.primary, LocalLook.current.panel).opens(onOpen).padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
            Name(card, colors.primary, align = TextAlign.Center)
            Distance(card, align = TextAlign.Center)
            About(card, align = TextAlign.Center)
        }
    }
}

/** The person is the moon, with stars on its orbits. */
@Composable
private fun MoonCard(card: Card, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(Modifier.aspectRatio(1f).drawBehind {
                for (ring in listOf(0.99f, 0.93f)) drawCircle(colors.primary.copy(alpha = 0.45f), size.width / 2 * ring, style = Stroke(1.dp.toPx()))
                drawCircle(Brush.radialGradient(listOf(colors.secondary.copy(alpha = 0.55f), Color.Transparent)), size.width / 2)
            }.padding(24.dp).border(2.dp, colors.secondary, CircleShape).padding(5.dp).clip(CircleShape)) { CardPhotos(card, onOpen) }
            for ((x, y, size) in listOf(Triple(-0.8f, -0.75f, 26), Triple(0.86f, -0.45f, 18), Triple(0.72f, 0.82f, 30), Triple(-0.88f, 0.6f, 16))) {
                ShapeIcon(LookShapes.Sparkle, colors.secondary, size.dp, Modifier.align(BiasAlignment(x, y)))
            }
            LikesYou(card, Modifier.align(Alignment.BottomCenter))
        }
        Column(Modifier.fillMaxWidth().opens(onOpen).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = gap) {
            Name(card, style = MaterialTheme.typography.displaySmall, align = TextAlign.Center)
            Distance(card, colors.primary, align = TextAlign.Center)
            About(card, align = TextAlign.Center)
        }
    }
}

/** The name is the biggest thing here. */
@Composable
private fun PosterCard(card: Card, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize().background(colors.primary)) {
        Box(Modifier.fillMaxSize().padding(start = 26.dp, bottom = 128.dp)) { CardPhotos(card, onOpen) }
        LikesYou(card, Modifier.align(Alignment.TopEnd).padding(top = 24.dp))
        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().opens(onOpen).padding(start = 14.dp, end = 14.dp, bottom = 14.dp)) {
            Text(inLook(card.name), color = colors.onPrimary, style = MaterialTheme.typography.displaySmall.copy(fontSize = 68.sp, lineHeight = 66.sp), maxLines = 1,
                    modifier = Modifier.background(colors.primary, RectangleShape).padding(end = 10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("${ageOf(card)}", color = colors.onPrimary, style = MaterialTheme.typography.titleLarge)
                Distance(card, colors.onPrimary)
            }
            About(card, colors.onPrimary)
        }
    }
}

/** Shutters are open, and there is something to read on the sill. */
@Composable
private fun WindowCard(card: Card, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.weight(1f)) {
            @Composable
            fun Shutter() = Box(Modifier.width(30.dp).fillMaxHeight().padding(vertical = 14.dp).background(colors.secondary).drawBehind {
                var y = 8.dp.toPx()
                while (y < size.height - 8.dp.toPx()) {
                    drawLine(colors.onSecondary.copy(alpha = 0.45f), Offset(5.dp.toPx(), y), Offset(size.width - 5.dp.toPx(), y), 2.dp.toPx())
                    y += 9.dp.toPx()
                }
            })
            Shutter()
            val frame = RoundedCornerShape(topStart = 90.dp, topEnd = 90.dp)
            Box(Modifier.weight(1f).fillMaxHeight().background(Color(0xFFFFFDF8), frame).border(1.dp, colors.primary, frame).padding(start = 10.dp, end = 10.dp, top = 10.dp).clip(frame)) {
                CardPhotos(card, onOpen)
                LikesYou(card, Modifier.align(Alignment.BottomCenter).padding(12.dp))
            }
            Shutter()
        }
        Column(Modifier.fillMaxWidth().shadow(5.dp).background(colors.primary).opens(onOpen).padding(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = gap) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Name(card, colors.onPrimary, modifier = Modifier.weight(1f))
                Distance(card, colors.onPrimary)
            }
            About(card, colors.onPrimary)
        }
    }
}

/** On the door of a fridge. */
@Composable
private fun SnapshotCard(card: Card, onOpen: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val ink = Color(0xFF20302F)
    Box(Modifier.fillMaxSize().padding(10.dp)) {
        Box(Modifier.fillMaxSize().rotate(3f).shadow(2.dp).background(Color(0xFFE9E6DF)))
        Column(Modifier.fillMaxSize().rotate(-1.6f).shadow(5.dp).background(Color(0xFFFFFFFC)).padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 10.dp)) {
            Box(Modifier.weight(1f)) {
                CardPhotos(card, onOpen)
                LikesYou(card, Modifier.align(Alignment.BottomEnd).padding(12.dp))
            }
            Column(Modifier.fillMaxWidth().opens(onOpen).padding(top = 10.dp)) {
                Name(card, ink)
                Distance(card, Color(0xFF4C5D59))
                About(card, ink, style = MaterialTheme.typography.titleSmall)
            }
        }
        Magnet(colors.secondary)
    }
}

@Composable
private fun BoxScope.Magnet(color: Color) = Box(Modifier.align(Alignment.TopCenter).offset(y = (-12).dp)) {
    ShapeIcon(LookShapes.Heart, Color.Black.copy(alpha = 0.25f), 44.dp, Modifier.offset(2.dp, 3.dp))
    ShapeIcon(LookShapes.Heart, color, 44.dp)
}
