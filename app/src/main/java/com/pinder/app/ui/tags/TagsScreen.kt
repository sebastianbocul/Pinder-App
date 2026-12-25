package com.pinder.app.ui.tags

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.models.PopularTagsObject
import com.pinder.app.models.TagsObject
import com.pinder.app.ui.keepSwipes
import com.pinder.app.ui.theme.PinderTheme

/**
 * @param myTags null until they are loaded
 * @param onSave gets the tag before editing, or null for a new one, and the tag to save
 */
@Composable
fun TagsScreen(myTags: List<TagsObject>?, popularTags: List<PopularTagsObject>?,
               onSave: (TagsObject?, TagsObject) -> Unit, onRemove: (TagsObject) -> Unit) {
    var chosenTab by rememberSaveable { mutableIntStateOf(0) }
    // The name of the tag in the window: one of my tags is edited, any other name is a new tag. Null when it is closed.
    var openedTag by rememberSaveable { mutableStateOf<String?>(null) }
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column {
            SecondaryTabRow(chosenTab, containerColor = MaterialTheme.colorScheme.background) {
                listOf(R.string.tags_mine, R.string.tags_popular).forEachIndexed { index, title ->
                    Tab(selected = index == chosenTab, onClick = { chosenTab = index }, text = { Text(stringResource(title)) })
                }
            }
            if (chosenTab == 0) {
                MyTags(myTags, onAdd = { openedTag = "" }, onOpen = { openedTag = it.tagName }, onRemove)
            } else {
                PopularTags(popularTags, myTags.orEmpty().mapTo(HashSet()) { it.tagName }, onOpen = { openedTag = it.tagName })
            }
        }
    }
    openedTag?.let { name ->
        val edited = myTags.orEmpty().find { it.tagName == name }
        EditTagDialog(edited, suggestedName = name, otherNames = myTags.orEmpty().mapTo(HashSet()) { it.tagName } - setOfNotNull(edited?.tagName),
                onSave = {
                    openedTag = null
                    onSave(edited, it)
                },
                onClose = { openedTag = null })
    }
}

@Composable
private fun MyTags(tags: List<TagsObject>?, onAdd: () -> Unit, onOpen: (TagsObject) -> Unit, onRemove: (TagsObject) -> Unit) = Box(Modifier.fillMaxSize()) {
    when {
        tags == null -> CircularProgressIndicator(Modifier.align(Alignment.Center))
        tags.isEmpty() -> Text(stringResource(R.string.tags_empty), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.Center).padding(32.dp))
        // The space at the end lets the last tag be scrolled above the button
        else -> LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tags, key = { it.tagName }) { tag ->
                RemovedBySwiping(onRemove = { onRemove(tag) }, Modifier.animateItem()) { MyTag(tag, onOpen, onRemove) }
            }
        }
    }
    ExtendedFloatingActionButton(onClick = onAdd, containerColor = MaterialTheme.colorScheme.primary,
            icon = { Icon(painterResource(R.drawable.ic_add_image), stringResource(R.string.tags_add)) }, text = { Text(stringResource(R.string.tags_add)) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp))
}

@Composable
private fun RemovedBySwiping(onRemove: () -> Unit, modifier: Modifier, content: @Composable () -> Unit) {
    val state = rememberSwipeToDismissBoxState()
    LaunchedEffect(state.currentValue) {
        if (state.currentValue == SwipeToDismissBoxValue.EndToStart) onRemove()
    }
    SwipeToDismissBox(state, enableDismissFromStartToEnd = false, modifier = modifier.keepSwipes(),
            backgroundContent = {
                Box(contentAlignment = Alignment.CenterEnd,
                        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(16.dp)).padding(20.dp)) {
                    Icon(painterResource(R.drawable.ic_close_black_24dp), null, tint = MaterialTheme.colorScheme.onSecondary)
                }
            }) { content() }
}

@Composable
private fun MyTag(tag: TagsObject, onOpen: (TagsObject) -> Unit, onRemove: (TagsObject) -> Unit) =
        Surface(onClick = { onOpen(tag) }, shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 16.dp, top = 10.dp, bottom = 10.dp, end = 4.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("#${tag.tagName}", style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.tags_details, tag.gender, tag.ageMin, tag.ageMax, distanceText(tag.distance)),
                            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { onRemove(tag) }) {
                    Icon(painterResource(R.drawable.ic_close_black_24dp), stringResource(R.string.tags_remove, tag.tagName),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

@Composable
private fun PopularTags(tags: List<PopularTagsObject>?, myNames: Set<String>, onOpen: (PopularTagsObject) -> Unit) =
        LazyColumn(contentPadding = PaddingValues(vertical = 8.dp), modifier = Modifier.fillMaxSize()) {
            items(tags.orEmpty(), key = { it.tagName }) { tag ->
                Row(verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onOpen(tag) }.padding(horizontal = 20.dp, vertical = 12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("#${tag.tagName}", style = MaterialTheme.typography.titleMedium)
                        Text(pluralStringResource(R.plurals.tags_people, tag.tagPopularity, tag.tagPopularity),
                                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (tag.tagName in myNames) {
                        Text(stringResource(R.string.tags_is_mine), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer, CircleShape).padding(horizontal = 12.dp, vertical = 6.dp))
                    }
                }
            }
        }

@Preview
@Composable
private fun TagsPreview() = PinderTheme {
    TagsScreen(listOf(TagsObject("bike", "Any", "18", "99", ANY_DISTANCE), TagsObject("date", "Female", "25", "35", "20")), emptyList(), { _, _ -> }, {})
}
