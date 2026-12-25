package com.pinder.app.settings

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.R
import com.pinder.app.ui.Avatar
import com.pinder.app.ui.PinderTheme
import com.pinder.app.ui.ScreenWithBack
import com.pinder.app.ui.look.LookButton
import com.pinder.app.ui.look.LookPanel

@Composable
fun BlockedRoute(onBack: () -> Unit, viewModel: BlockedViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(state.answer) {
        val (person, isUnblocked) = state.answer ?: return@LaunchedEffect
        val text = if (isUnblocked) R.string.blocked_unblocked else R.string.blocked_not_unblocked
        Toast.makeText(context, context.getString(text, person.name ?: context.getString(R.string.blocked_deleted)), Toast.LENGTH_SHORT).show()
        viewModel.answerShown()
    }
    BlockedScreen(state, viewModel::unblock, viewModel::load, onBack)
}

/** People I blocked, who can be unblocked. */
@Composable
fun BlockedScreen(state: BlockedUiState, onUnblock: (BlockedPerson) -> Unit, onTryAgain: () -> Unit, onBack: () -> Unit) {
    var chosenId by rememberSaveable { mutableStateOf<String?>(null) }
    ScreenWithBack(stringResource(R.string.blocked), onBack) {
        when {
            state.hasFailed -> Centered {
                Text(stringResource(R.string.blocked_failed), textAlign = TextAlign.Center)
                LookButton(onClick = onTryAgain) { Text(stringResource(R.string.blocked_again)) }
            }
            state.people == null -> Centered { CircularProgressIndicator() }
            state.people.isEmpty() -> Centered { Text(stringResource(R.string.blocked_nobody), textAlign = TextAlign.Center) }
            else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item(key = "details") { Text(stringResource(R.string.blocked_details), Modifier.padding(bottom = 8.dp), style = MaterialTheme.typography.bodyMedium) }
                items(state.people, key = { it.id }) { person ->
                    Person(person, isEnabled = person.id !in state.unblocking, onUnblock = { chosenId = person.id }, Modifier.animateItem())
                }
            }
        }
    }
    state.people?.find { it.id == chosenId }?.let { person ->
        AlertDialog(onDismissRequest = { chosenId = null },
                title = { Text(stringResource(R.string.blocked_question, person.nameOrDeleted())) },
                text = { Text(stringResource(R.string.blocked_question_details)) },
                confirmButton = {
                    TextButton(onClick = {
                        chosenId = null
                        onUnblock(person)
                    }) { Text(stringResource(R.string.blocked_unblock)) }
                },
                dismissButton = { TextButton(onClick = { chosenId = null }) { Text(stringResource(R.string.cancel)) } })
    }
}

@Composable
private fun Person(person: BlockedPerson, isEnabled: Boolean, onUnblock: () -> Unit, modifier: Modifier) = LookPanel(modifier.fillMaxWidth()) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(12.dp)) {
        Avatar(person.imageUrl, 48.dp)
        Text(person.nameOrDeleted(), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        TextButton(onClick = onUnblock, enabled = isEnabled) { Text(stringResource(R.string.blocked_unblock)) }
    }
}

@Composable
private fun BlockedPerson.nameOrDeleted() = name ?: stringResource(R.string.blocked_deleted)

@Composable
private fun Centered(content: @Composable () -> Unit) = Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) { content() }
}

@Preview
@Composable
private fun BlockedPreview() = PinderTheme {
    BlockedScreen(BlockedUiState(listOf(BlockedPerson("1", "Adam", "default"), BlockedPerson("2", null, null))), {}, {}, {})
}
