package com.pinder.app.matches

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.ui.Avatar
import com.pinder.app.ui.PinderTheme
import com.pinder.app.ui.look.LocalLook
import com.pinder.app.ui.look.LookScreen
import com.pinder.app.ui.look.LookTitle
import com.pinder.app.ui.look.MatchList

/**
 * People nobody has written to yet, and under them conversations.
 *
 * @param state null while matches are loading
 * @param onChooseTag gets null when all matches should be shown. Without it tags are hidden
 * @param onOpenMap without it there is no button of the map
 * @param question shown over the matches, but only when there are any
 */
@Composable
fun MatchesScreen(state: MatchesUiState?, onOpenChat: (MatchesObject) -> Unit,
                  onChooseTag: ((String?) -> Unit)? = null, onOpenMap: (() -> Unit)? = null,
                  question: (@Composable (Modifier) -> Unit)? = null) {
    LookScreen {
        Column {
            Header(onOpenMap)
            when {
                state == null -> Centered { CircularProgressIndicator() }
                state.matches.isEmpty() -> Centered {
                    Text(stringResource(R.string.matches_empty), color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
                else -> {
                    if (onChooseTag != null && state.tags.isNotEmpty()) Tags(state.tags, state.chosenTag, onChooseTag)
                    val (new, conversations) = state.matches.partition { it.lastMessage == null }
                    val list = LocalLook.current.list
                    LazyColumn(contentPadding = PaddingValues(vertical = 4.dp)) {
                        if (question != null) item(key = "question") { question(Modifier.padding(horizontal = 16.dp, vertical = 8.dp).animateItem()) }
                        if (new.isNotEmpty()) item(key = "new") { NewMatches(new, onOpenChat) }
                        if (conversations.isNotEmpty()) item(key = "conversations") { Subtitle(stringResource(R.string.matches_messages)) }
                        if (list == MatchList.TILES) {
                            items(conversations.chunked(2), key = { it.first().userId }) { ConversationTiles(it, onOpenChat, Modifier.animateItem()) }
                        } else {
                            items(conversations, key = { it.userId }) { ConversationInLook(it, onClick = { onOpenChat(it) }, Modifier.animateItem()) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(onOpenMap: (() -> Unit)?) =
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 4.dp)) {
            LookTitle(stringResource(R.string.matches), Modifier.padding(vertical = 4.dp))
            Spacer(Modifier.weight(1f))
            if (onOpenMap != null) IconButton(onClick = onOpenMap) {
                Icon(painterResource(R.drawable.ic_place_black_24dp), stringResource(R.string.matches_map), tint = MaterialTheme.colorScheme.primary)
            }
        }

@Composable
private fun Tags(tags: List<String>, chosenTag: String?, onChooseTag: (String?) -> Unit) =
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Tag(stringResource(R.string.matches_all_tags), chosenTag == null) { onChooseTag(null) } }
            items(tags) { tag -> Tag("#$tag", chosenTag == tag) { onChooseTag(tag) } }
        }

@Composable
private fun Tag(text: String, isChosen: Boolean, onClick: () -> Unit) =
        FilterChip(selected = isChosen, onClick = onClick, label = { Text(text) }, shape = CircleShape)

@Composable
private fun Subtitle(text: String) =
        Text(text, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp))

@Composable
private fun NewMatches(matches: List<MatchesObject>, onOpenChat: (MatchesObject) -> Unit) = Column {
    Subtitle(stringResource(R.string.matches_new))
    LazyRow(contentPadding = PaddingValues(horizontal = 8.dp)) {
        items(matches, key = { it.userId }) { match ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.width(88.dp).clip(MaterialTheme.shapes.medium).clickable { onOpenChat(match) }.padding(8.dp)) {
                Avatar(match.profileImageUrl, 68.dp)
                Text(match.name, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun Centered(content: @Composable () -> Unit) =
        Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) { content() }

@Preview
@Composable
private fun MatchesPreview() = PinderTheme {
    MatchesScreen(MatchesUiState(listOf("bike", "music"), "bike", listOf(
            MatchesObject("1", "Adam", "default", "Saturday at 8?", false, true, "3", listOf("bike")),
            MatchesObject("2", "Ewa", "default", "See you!", true, false, "2", listOf("bike")),
            MatchesObject("3", "Ola", "default", null, false, false, "1", listOf("bike", "music")))), {})
}
