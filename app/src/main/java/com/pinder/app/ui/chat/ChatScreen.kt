package com.pinder.app.ui.chat

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.models.ChatObject
import com.pinder.app.ui.Avatar
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.util.Resource.Status

/** @param messages from the oldest; must be a new list after each change */
@Composable
fun ChatScreen(name: String, imageUrl: String?, status: Status, messages: List<ChatObject>,
               onSend: (String) -> Unit, onOpenProfile: () -> Unit, onBack: () -> Unit) {
    Scaffold(
            topBar = { ChatTopBar(name, imageUrl, onOpenProfile, onBack) },
            bottomBar = {
                Box(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))) {
                    if (status == Status.EMPTY) NotAMatch() else MessageInput(canSend = status == Status.SUCCESS, onSend)
                }
            },
            contentWindowInsets = WindowInsets.safeDrawing) { padding ->
        when {
            messages.isNotEmpty() -> Messages(messages, padding)
            status == Status.LOADING -> Centered(padding) { CircularProgressIndicator() }
            status == Status.ERROR -> Centered(padding) { Hint(stringResource(R.string.chat_error)) }
            status == Status.SUCCESS -> Centered(padding) { NoMessages(name, imageUrl) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatTopBar(name: String, imageUrl: String?, onOpenProfile: () -> Unit, onBack: () -> Unit) {
    TopAppBar(
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(painterResource(R.drawable.ic_back_arrow), stringResource(R.string.back))
                }
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                                .clip(MaterialTheme.shapes.medium)
                                .clickable(onClickLabel = stringResource(R.string.chat_open_profile), onClick = onOpenProfile)
                                .padding(4.dp)) {
                    Avatar(imageUrl, 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(name, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.width(8.dp))
                }
            },
            windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
}

@Composable
private fun Messages(messages: List<ChatObject>, padding: PaddingValues) {
    // Reversed, so the newest messages stay visible above the keyboard
    val list = rememberLazyListState()
    LaunchedEffect(messages.size) {
        // Somebody reading older messages is not interrupted
        if (messages.last().currentUser || list.firstVisibleItemIndex <= 1) list.animateScrollToItem(0)
    }
    LazyColumn(state = list, reverseLayout = true, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier.fillMaxSize().padding(padding)) {
        items(messages.size, key = { messages.lastIndex - it }) { fromNewest ->
            val position = messages.lastIndex - fromNewest
            val message = messages[position]
            val isLastInRow = messages.getOrNull(position + 1)?.currentUser != message.currentUser
            Message(message, isLastInRow, Modifier.padding(bottom = if (isLastInRow) 10.dp else 3.dp))
        }
    }
}

@Composable
private fun Message(message: ChatObject, isLastInRow: Boolean, modifier: Modifier) {
    val isMine = message.currentUser
    Row(horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Bottom, modifier = modifier.fillMaxWidth()) {
        if (!isMine) {
            if (isLastInRow) Avatar(message.profileImageUrl, 32.dp) else Spacer(Modifier.width(32.dp))
            Spacer(Modifier.width(8.dp))
        }
        val tail = if (isLastInRow) 4.dp else 20.dp
        Surface(
                color = if (isMine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (isMine) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                shape = RoundedCornerShape(20.dp, 20.dp, bottomEnd = if (isMine) tail else 20.dp, bottomStart = if (isMine) 20.dp else tail),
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
                onValueChange = { draft = it },
                placeholder = { Text(stringResource(R.string.chat_message_hint)) },
                maxLines = 6,
                shape = RoundedCornerShape(28.dp),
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
                modifier = Modifier.size(56.dp)) {
            Icon(painterResource(R.drawable.ic_baseline_send_message), stringResource(R.string.chat_send))
        }
    }
}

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
private fun Centered(padding: PaddingValues, content: @Composable () -> Unit) =
        Box(Modifier.fillMaxSize().padding(padding).padding(32.dp), contentAlignment = Alignment.Center) { content() }

@Preview
@Composable
private fun ChatPreview() = PinderTheme {
    ChatScreen("Adam", null, Status.SUCCESS, listOf(
            ChatObject("Hi Ania! I saw you run too.", false, null),
            ChatObject("Do you know any good routes nearby?", false, null),
            ChatObject("Yes, the one along the bay is great", true, null)), {}, {}, {})
}
