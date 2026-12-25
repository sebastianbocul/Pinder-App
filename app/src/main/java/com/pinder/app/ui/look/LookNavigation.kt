package com.pinder.app.ui.look

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pinder.app.R

/**
 * @param icon a drawing from the resources
 * @param unread how many things wait there. Nothing is shown for 0
 */
class NavigationItem(val title: String, val icon: Int, val isChosen: Boolean, val unread: Int = 0, val onChoose: () -> Unit) {
    val count get() = if (unread > 99) "99+" else "$unread"

    /** For looks without pictures, which have no place for a badge. */
    val titleWithCount get() = if (unread == 0) title else "$title ($count)"
}

/** The buttons at the bottom of the main screen, drawn in one of ten ways. */
@Composable
fun LookNavigation(items: List<NavigationItem>, modifier: Modifier = Modifier) {
    val row = modifier.fillMaxWidth().selectableGroup()
    when (LocalLook.current.navigation) {
        Navigation.BAR -> Bar(items, row.background(MaterialTheme.colorScheme.surfaceVariant))
        Navigation.PLAIN -> Bar(items, row)
        Navigation.STATIONS -> Stations(items, row)
        Navigation.PILL -> Pill(items, row)
        Navigation.WORDS -> Words(items, row)
        Navigation.FOLDERS -> Folders(items, row)
        Navigation.HANGING -> Hanging(items, row)
        Navigation.MENU -> Menu(items, row)
        Navigation.PANEL -> Panel(items, row)
        Navigation.STICKERS -> Stickers(items, row)
    }
}

private fun Modifier.choosable(item: NavigationItem) = selectable(item.isChosen, role = Role.Tab, onClick = item.onChoose)

@Composable
private fun Icon(item: NavigationItem, size: Dp = 24.dp, color: Color = LocalContentColor.current) =
        BadgedBox(badge = { if (item.unread > 0) UnreadBadge(item) }) { Icon(painterResource(item.icon), null, Modifier.size(size), color) }

@Composable
private fun UnreadBadge(item: NavigationItem) {
    val description = pluralStringResource(R.plurals.tab_unread, item.unread, item.unread)
    Badge(Modifier.clearAndSetSemantics { contentDescription = description }) { Text(item.count) }
}

@Composable
private fun Title(item: NavigationItem, color: Color, modifier: Modifier = Modifier, text: String = item.title) =
        Text(inLook(text), modifier, color, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)

@Composable
private fun Bar(items: List<NavigationItem>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.padding(vertical = 6.dp)) {
        for (item in items) Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f).choosable(item).padding(vertical = 4.dp)) {
            val color = if (item.isChosen) colors.primary else colors.onSurfaceVariant
            Icon(item, 26.dp, color)
            Title(item, color)
        }
    }
}

/** Tabs are stations of one line, and the train stands at the chosen one. */
@Composable
private fun Stations(items: List<NavigationItem>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.background(colors.background).drawBehind {
        val y = 27.dp.toPx()
        val half = size.width / items.size / 2
        drawLine(colors.primary, Offset(half, y), Offset(size.width - half, y), 7.dp.toPx())
    }) {
        for (item in items) Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f).choosable(item).padding(bottom = 8.dp)) {
            Box(Modifier.height(54.dp), contentAlignment = Alignment.Center) {
                val size = if (item.isChosen) 46.dp else 34.dp
                Box(Modifier.size(size).background(if (item.isChosen) colors.primary else colors.background, CircleShape).border(5.dp, colors.primary, CircleShape),
                        contentAlignment = Alignment.Center) { Icon(item, if (item.isChosen) 24.dp else 17.dp, if (item.isChosen) colors.onPrimary else colors.primary) }
            }
            Title(item, if (item.isChosen) colors.primary else colors.onSurfaceVariant)
        }
    }
}

/** Floats above the screen. Only the chosen tab has its name written. */
@Composable
private fun Pill(items: List<NavigationItem>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(horizontalArrangement = Arrangement.Center, modifier = modifier.padding(top = 6.dp, bottom = 12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.shadow(6.dp, CircleShape).background(colors.surfaceVariant, CircleShape).framed(CircleShape).padding(6.dp)) {
            for (item in items) {
                val background = if (item.isChosen) colors.primary else Color.Transparent
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.clip(CircleShape).background(background).choosable(item).padding(horizontal = 18.dp, vertical = 12.dp)
                                .semantics { if (!item.isChosen) contentDescription = item.title }) {
                    Icon(item, color = if (item.isChosen) colors.onPrimary else colors.onSurfaceVariant)
                    if (item.isChosen) Title(item, colors.onPrimary)
                }
            }
        }
    }
}

/** No pictures at all. */
@Composable
private fun Words(items: List<NavigationItem>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(modifier.background(colors.background.copy(alpha = 0.85f)).drawBehind { drawLine(colors.onBackground, Offset.Zero, Offset(size.width, 0f), 2.dp.toPx()) }) {
        for (item in items) Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).choosable(item).drawBehind {
            if (item.isChosen) drawRect(colors.primary, size = size.copy(height = 6.dp.toPx()))
        }.padding(vertical = 18.dp)) { Title(item, if (item.isChosen) colors.primary else colors.onSurfaceVariant, text = item.titleWithCount) }
    }
}

/** Cards in a drawer: the chosen one is pulled out. */
@Composable
private fun Folders(items: List<NavigationItem>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = modifier.padding(horizontal = 10.dp)) {
        for (item in items) {
            val shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)
            val color = if (item.isChosen) colors.primary else colors.surfaceVariant
            val content = if (item.isChosen) colors.onPrimary else colors.onSurfaceVariant
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f).clip(shape).background(color).framed(shape).choosable(item).padding(top = if (item.isChosen) 12.dp else 7.dp, bottom = 8.dp)) {
                Icon(item, 22.dp, content)
                Title(item, content)
            }
        }
    }
}

/** Lanterns or charms on a string. The chosen one shines. */
@Composable
private fun Hanging(items: List<NavigationItem>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = if (LocalLook.current == Look.FESTIVAL) LookShapes.Lantern else LookShapes.Heart
    Row(modifier.background(colors.background.copy(alpha = 0.6f)).drawBehind {
        drawLine(colors.onSurfaceVariant, Offset(0f, 6.dp.toPx()), Offset(size.width, 6.dp.toPx()), 2.dp.toPx())
        for (item in items.indices) {
            val x = size.width * (item + 0.5f) / items.size
            drawLine(colors.onSurfaceVariant, Offset(x, 6.dp.toPx()), Offset(x, 20.dp.toPx()), 2.dp.toPx())
        }
    }) {
        for (item in items) Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f).choosable(item).padding(top = 14.dp, bottom = 8.dp)) {
            Box(Modifier.size(56.dp, 50.dp).background(if (item.isChosen) colors.primary else colors.surfaceVariant, shape), contentAlignment = Alignment.Center) {
                Icon(item, 22.dp, if (item.isChosen) colors.onPrimary else colors.onSurfaceVariant)
            }
            Title(item, if (item.isChosen) colors.primary else colors.onSurfaceVariant)
        }
    }
}

/** A list of commands with an arrow at the chosen one. */
@Composable
private fun Menu(items: List<NavigationItem>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = LocalLook.current.panel
    Row(modifier.padding(8.dp).background(colors.surfaceVariant, shape).framed(shape).padding(6.dp)) {
        for (item in items) Text((if (item.isChosen) "▶" else " ") + inLook(item.titleWithCount), color = if (item.isChosen) colors.primary else colors.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge, maxLines = 1,
                modifier = Modifier.weight(1f).choosable(item).padding(vertical = 16.dp, horizontal = 4.dp).semantics { contentDescription = item.titleWithCount })
    }
}

/** Blocks close to each other, like the panels of a comic or the buttons of a machine. */
@Composable
private fun Panel(items: List<NavigationItem>, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
        for (item in items) {
            val shape: Shape = if (LocalLook.current == Look.MANGA) LookShapes.slanted(10.dp) else LocalLook.current.button
            val content = if (item.isChosen) colors.onPrimary else colors.onBackground
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    modifier = Modifier.weight(1f).clip(shape).background(if (item.isChosen) colors.primary else colors.background).framed(shape).choosable(item)
                            .padding(vertical = 15.dp, horizontal = 8.dp)) {
                if (item.isChosen) Icon(item, 16.dp, content)
                Title(item, content, text = if (item.isChosen) item.title else item.titleWithCount)
            }
        }
    }
}

@Composable
private fun RowScope.Sticker(item: NavigationItem, tilt: Float) {
    val colors = MaterialTheme.colorScheme
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f).choosable(item).padding(vertical = 6.dp)) {
        val shape = LocalLook.current.panel
        Box(contentAlignment = Alignment.Center, modifier = Modifier.offset(y = if (item.isChosen) (-6).dp else 0.dp).rotate(tilt).shadow(3.dp, shape)
                .background(if (item.isChosen) colors.primary else colors.primaryContainer, shape).border(BorderStroke(3.dp, Color.White), shape).size(52.dp, 42.dp)) {
            Icon(item, color = if (item.isChosen) colors.onPrimary else colors.onPrimaryContainer)
        }
        Title(item, if (item.isChosen) colors.primary else colors.onSurfaceVariant)
    }
}

/** Stuck a little crookedly. */
@Composable
private fun Stickers(items: List<NavigationItem>, modifier: Modifier) = Row(modifier.background(MaterialTheme.colorScheme.background.copy(alpha = 0.7f))) {
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
        items.forEachIndexed { index, item -> Sticker(item, tilt = listOf(-6f, 4f, -3f)[index % 3]) }
    }
}
