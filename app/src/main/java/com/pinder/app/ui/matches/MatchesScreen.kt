package com.pinder.app.ui.matches

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.models.MatchesObject
import com.pinder.app.ui.Avatar
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.viewmodels.MatchesState

/**
 * @param state null while matches are loading
 * @param onChooseTag gets null when all matches should be shown
 */
@Composable
fun MatchesScreen(state: MatchesState?, onChooseTag: (String?) -> Unit, onOpenChat: (MatchesObject) -> Unit, onOpenMap: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column {
            Header(onOpenMap)
            when {
                state == null -> Centered { CircularProgressIndicator() }
                state.matches.isEmpty() -> Centered {
                    Text(stringResource(R.string.matches_empty), color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
                else -> {
                    if (state.tags.isNotEmpty()) Tags(state.tags, state.chosenTag, onChooseTag)
                    LazyColumn(contentPadding = PaddingValues(vertical = 4.dp)) {
                        items(state.matches, key = { it.userId }) { Match(it, onClick = { onOpenChat(it) }, Modifier.animateItem()) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(onOpenMap: () -> Unit) =
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 4.dp)) {
            Text(stringResource(R.string.matches), style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
            IconButton(onClick = onOpenMap) {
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
private fun Match(match: MatchesObject, onClick: () -> Unit, modifier: Modifier) {
    val isUnanswered = !match.isCreatedByMe
    val message = match.lastMessage
    Row(verticalAlignment = Alignment.CenterVertically,
            modifier = modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp)) {
        Avatar(match.profileImageUrl, 56.dp)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(match.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    fontWeight = if (isUnanswered) FontWeight.Bold else FontWeight.Normal)
            Text(
                    when {
                        message == null -> stringResource(R.string.matches_no_messages)
                        match.isCreatedByMe -> stringResource(R.string.matches_my_message, message)
                        else -> message
                    },
                    style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    color = if (isUnanswered) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isUnanswered) FontWeight.Bold else FontWeight.Normal)
        }
        if (isUnanswered) {
            Spacer(Modifier.width(12.dp))
            val description = stringResource(R.string.matches_unanswered)
            Box(Modifier.size(10.dp).background(MaterialTheme.colorScheme.secondary, CircleShape).semantics { contentDescription = description })
        }
    }
}

@Composable
private fun Centered(content: @Composable () -> Unit) =
        Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) { content() }

@Preview
@Composable
private fun MatchesPreview() = PinderTheme {
    MatchesScreen(MatchesState(listOf("bike", "music"), "bike", listOf(
            MatchesObject("1", "Adam", "default", "Saturday at 8?", false, "3", listOf("bike")),
            MatchesObject("2", "Ewa", "default", "See you!", true, "2", listOf("bike")),
            MatchesObject("3", "Ola", "default", null, false, "1", listOf("bike", "music")))), {}, {}, {})
}
