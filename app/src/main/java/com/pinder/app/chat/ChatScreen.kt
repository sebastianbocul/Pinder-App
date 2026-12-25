package com.pinder.app.chat

import android.text.format.DateUtils
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.common.Resource.Status
import com.pinder.app.ui.Avatar
import com.pinder.app.ui.PinderTheme
import com.pinder.app.ui.ScreenWithBack
import com.pinder.app.ui.look.LocalLook
import com.pinder.app.ui.look.LookTitle
import com.pinder.app.ui.look.bubble
import com.pinder.app.ui.look.frame
import kotlinx.coroutines.flow.first

/** Older messages are loaded when so many of the loaded ones are left above. */
private const val OLDER_BEFORE = 10

/** Only somebody close to the limit has to know about it. */
private const val COUNTED_FROM = MAX_MESSAGE_LENGTH - 200

/** @param messages from the oldest; must be a new list after each change */
@Composable
fun ChatScreen(name: String, imageUrl: String?, status: Status, messages: List<ChatObject>,
               onSend: (String) -> Unit, onOpenProfile: () -> Unit, onBack: () -> Unit,
               onLoadOlder: () -> Unit = {}) {
    ScreenWithBack(onBack, title = { Person(name, imageUrl, onOpenProfile) }, bottom = {
        Box(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))) {
            if (status == Status.EMPTY) NotAMatch() else MessageInput(canSend = status == Status.SUCCESS, onSend)
        }
    }) {
        when {
            messages.isNotEmpty() -> Messages(messages, onLoadOlder)
            status == Status.LOADING -> Centered { CircularProgressIndicator() }
            status == Status.ERROR -> Centered { Hint(stringResource(R.string.chat_error)) }
            status == Status.SUCCESS -> Centered { NoMessages(name, imageUrl) }
        }
    }
}

@Composable
private fun Person(name: String, imageUrl: String?, onOpenProfile: () -> Unit) =
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier
                .clip(MaterialTheme.shapes.medium)
                .clickable(onClickLabel = stringResource(R.string.chat_open_profile), onClick = onOpenProfile)
                .padding(4.dp)) {
            Avatar(imageUrl, 44.dp)
            LookTitle(name, style = MaterialTheme.typography.titleLarge)
        }

@Composable
private fun Messages(messages: List<ChatObject>, onLoadOlder: () -> Unit) {
    // Reversed, so the newest messages stay visible above the keyboard
    val list = rememberLazyListState()
    LaunchedEffect(messages.last().id) {
        // Somebody reading older messages is not interrupted
        if (messages.last().currentUser || list.firstVisibleItemIndex <= 1) list.animateScrollToItem(0)
    }
    val loadOlder by rememberUpdatedState(onLoadOlder)
    LaunchedEffect(list, messages.first().id) {
        // Before the oldest one is visible, so that nobody waits
        snapshotFlow { list.layoutInfo.run { (visibleItemsInfo.lastOrNull()?.index ?: 0) >= totalItemsCount - OLDER_BEFORE } }.first { it }
        loadOlder()
    }
    LazyColumn(state = list, reverseLayout = true, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier.fillMaxSize()) {
        items(messages.size, key = { messages[messages.lastIndex - it].id }) { fromNewest ->
            val position = messages.lastIndex - fromNewest
            val message = messages[position]
            val isLastInRow = messages.getOrNull(position + 1)?.currentUser != message.currentUser
            Column {
                timeAbove(messages.getOrNull(position - 1), message)?.let { SentAt(it) }
                Message(message, isLastInRow, Modifier.padding(bottom = if (isLastInRow) 10.dp else 3.dp))
            }
        }
    }
}

/** Not above each message: only when some time has passed since the previous one. */
private fun timeAbove(previous: ChatObject?, message: ChatObject): Long? =
        message.sentAt?.takeIf { previous?.sentAt == null || it - previous.sentAt >= DateUtils.HOUR_IN_MILLIS || !isSameDay(it, previous.sentAt) }

@Composable
private fun SentAt(time: Long) = Text(describeTime(time), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 10.dp))

@Composable
private fun Message(message: ChatObject, isLastInRow: Boolean, modifier: Modifier) {
    val isMine = message.currentUser
    Row(horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Bottom, modifier = modifier.fillMaxWidth()) {
        if (!isMine) {
            if (isLastInRow) Avatar(message.profileImageUrl, 32.dp) else Spacer(Modifier.width(32.dp))
            Spacer(Modifier.width(8.dp))
        }
        Surface(
                color = if (isMine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (isMine) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                shape = LocalLook.current.bubble(isMine, isLastInRow), border = frame(),
                modifier = Modifier.weight(1f, fill = false).padding(start = if (isMine) 56.dp else 0.dp, end = if (isMine) 0.dp else 40.dp)
                        .widthIn(max = 480.dp)) {
            Text(message.message, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp))
        }
    }
}

@Composable
private fun MessageInput(canSend: Boolean, onSend: (String) -> Unit) {
    var draft by rememberSaveable { mutableStateOf("") }
    Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
        TextField(
                value = draft,
                onValueChange = { draft = shorten(it) },
                supportingText = if (draft.length < COUNTED_FROM) null else ({ Text("${draft.length}/$MAX_MESSAGE_LENGTH") }),
                placeholder = { Text(stringResource(R.string.chat_message_hint)) },
                maxLines = 6,
                shape = MaterialTheme.shapes.large,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent),
                modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        FilledIconButton(
                onClick = {
                    onSend(draft)
                    draft = ""
                },
                enabled = canSend && draft.isNotBlank(),
                shape = LocalLook.current.button,
                modifier = Modifier.size(56.dp)) {
            Icon(painterResource(R.drawable.ic_baseline_send_message), stringResource(R.string.chat_send))
        }
    }
}

/** An emoji can take two places, and half of it is not a letter. */
private fun shorten(text: String) = text.take(MAX_MESSAGE_LENGTH).let { if (it.length < text.length && it.last().isHighSurrogate()) it.dropLast(1) else it }

@Composable
private fun NotAMatch() = Text(
        stringResource(R.string.chat_not_a_match),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(20.dp))

@Composable
private fun NoMessages(name: String, imageUrl: String?) {
    // Existing messages come a moment after the chat is found, so do not flash this before them
    val visible = remember { MutableTransitionState(false).apply { targetState = true } }
    AnimatedVisibility(visible, enter = fadeIn(tween(delayMillis = 700))) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Avatar(imageUrl, 96.dp)
            Hint(stringResource(R.string.chat_no_messages, name))
        }
    }
}

@Composable
private fun Hint(text: String) =
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)

@Composable
private fun Centered(content: @Composable () -> Unit) =
        Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) { content() }

@Preview
@Composable
private fun ChatPreview() = PinderTheme {
    ChatScreen("Adam", null, Status.SUCCESS, listOf(
            ChatObject("Hi Ania! I saw you run too.", false, null, "1", 1_800_000_000_000),
            ChatObject("Do you know any good routes nearby?", false, null, "2"),
            ChatObject("Yes, the one along the bay is great", true, null, "3")), {}, {}, {})
}
