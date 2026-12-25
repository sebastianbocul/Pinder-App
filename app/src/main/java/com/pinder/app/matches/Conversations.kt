package com.pinder.app.matches

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.ui.Avatar
import com.pinder.app.ui.look.LocalLook
import com.pinder.app.ui.look.LookPanel
import com.pinder.app.ui.look.MatchList
import com.pinder.app.ui.look.ShapeIcon
import com.pinder.app.ui.look.bubble
import com.pinder.app.ui.look.inLook

/** One conversation in the full width of the screen. */
@Composable
internal fun ConversationInLook(match: MatchesObject, onClick: () -> Unit, modifier: Modifier) = when (LocalLook.current.list) {
    MatchList.STATIONS -> Stop(match, onClick, modifier)
    MatchList.PANELS -> LookPanel(modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 5.dp).clip(LocalLook.current.panel).clickable(onClick = onClick)) {
        Line(match, Modifier.padding(horizontal = 16.dp, vertical = 12.dp))
    }
    MatchList.SPEECH -> Speech(match, onClick, modifier)
    else -> Line(match, modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp))
}

@Composable
private fun Line(match: MatchesObject, modifier: Modifier) =
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = modifier) {
            Avatar(match.profileImageUrl, 58.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) { Texts(match) }
            Unanswered(match)
        }

/** People live at the stations of one line. */
@Composable
private fun Stop(match: MatchesObject, onClick: () -> Unit, modifier: Modifier) {
    val color = MaterialTheme.colorScheme.primary
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = modifier.fillMaxWidth().clickable(onClick = onClick).drawBehind {
                val x = 46.dp.toPx()
                drawLine(color, Offset(x, 0f), Offset(x, size.height), 6.dp.toPx())
            }.padding(horizontal = 16.dp, vertical = 9.dp)) {
        Box(Modifier.size(60.dp).background(color, LocalLook.current.avatar).padding(4.dp), contentAlignment = Alignment.Center) { Avatar(match.profileImageUrl, 52.dp) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) { Texts(match) }
        Unanswered(match)
    }
}

/** The last message is in a bubble, as if it was just said. */
@Composable
private fun Speech(match: MatchesObject, onClick: () -> Unit, modifier: Modifier) =
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 7.dp)) {
            Avatar(match.profileImageUrl, 62.dp)
            LookPanel(Modifier.weight(1f), shape = LocalLook.current.bubble(isMine = false, isLast = true)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) { Texts(match) }
                    Unanswered(match)
                }
            }
        }

/** Two conversations next to each other. The second one may be missing. */
@Composable
internal fun ConversationTiles(matches: List<MatchesObject>, onOpenChat: (MatchesObject) -> Unit, modifier: Modifier) =
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)) {
            for (match in matches) LookPanel(Modifier.weight(1f).clip(LocalLook.current.panel).clickable { onOpenChat(match) }) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.padding(12.dp)) {
                    Box(Modifier.padding(bottom = 6.dp)) {
                        Avatar(match.profileImageUrl, 116.dp)
                        Box(Modifier.align(Alignment.TopEnd)) { Unanswered(match) }
                    }
                    Texts(match)
                }
            }
            if (matches.size == 1) Spacer(Modifier.weight(1f))
        }

@Composable
private fun ColumnScope.Texts(match: MatchesObject) {
    val message = match.lastMessage.orEmpty()
    val isUnanswered = !match.isCreatedByMe
    Text(inLook(match.name), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    Text(if (match.isCreatedByMe) stringResource(R.string.matches_my_message, message) else message,
            style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis,
            color = if (isUnanswered) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (isUnanswered) FontWeight.Bold else null)
}

/** Points out that it is my turn to write. */
@Composable
private fun Unanswered(match: MatchesObject) {
    if (match.isCreatedByMe) return
    val description = stringResource(R.string.matches_unanswered)
    Box(Modifier.size(22.dp).background(MaterialTheme.colorScheme.background, CircleShape).semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
        ShapeIcon(LocalLook.current.yesShape, MaterialTheme.colorScheme.secondary, 15.dp)
    }
}
