package com.pinder.app.ui.userprofile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.models.UserProfile
import com.pinder.app.ui.AnswerButtons
import com.pinder.app.ui.Dots
import com.pinder.app.ui.Photo
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.util.BirthDate
import com.pinder.app.util.StringDateToAge
import kotlin.math.roundToInt

/** What can be done with the person. */
enum class Relation { ME, NOBODY, CARD, MATCH }

class UserProfileActions(
        val onBack: () -> Unit = {},
        val onAnswer: (isLiked: Boolean) -> Unit = {},
        val onUnmatch: () -> Unit = {},
        val onReport: (message: String) -> Unit = {})

/** @param profile null until it is loaded */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(profile: UserProfile?, relation: Relation, actions: UserProfileActions) {
    var isReporting by rememberSaveable { mutableStateOf(false) }
    var isUnmatching by rememberSaveable { mutableStateOf(false) }
    Scaffold(
            topBar = {
                TopAppBar(title = {},
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                        navigationIcon = {
                            IconButton(onClick = actions.onBack) { Icon(painterResource(R.drawable.ic_back_arrow), stringResource(R.string.back)) }
                        },
                        actions = {
                            if (relation != Relation.ME) TextButton(onClick = { isReporting = true }) { Text(stringResource(R.string.user_report)) }
                        })
            },
            bottomBar = {
                val modifier = Modifier.navigationBarsPadding().padding(16.dp)
                when (relation) {
                    Relation.CARD -> AnswerButtons(modifier, actions.onAnswer)
                    Relation.MATCH -> OutlinedButton(onClick = { isUnmatching = true }, modifier.fillMaxWidth()) { Text(stringResource(R.string.user_unmatch)) }
                    else -> {}
                }
            }) { padding ->
        if (profile == null) {
            Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) { CircularProgressIndicator() }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) { Details(profile) }
        }
    }
    val name = profile?.name.orEmpty()
    if (isReporting) {
        ReportDialog(name, onClose = { isReporting = false }) {
            isReporting = false
            actions.onReport(it)
        }
    }
    if (isUnmatching) {
        AlertDialog(onDismissRequest = { isUnmatching = false },
                title = { Text(stringResource(R.string.user_unmatch_title, name)) },
                text = { Text(stringResource(R.string.user_unmatch_details)) },
                confirmButton = {
                    TextButton(onClick = {
                        isUnmatching = false
                        actions.onUnmatch()
                    }) { Text(stringResource(R.string.user_unmatch)) }
                },
                dismissButton = { TextButton(onClick = { isUnmatching = false }) { Text(stringResource(R.string.cancel)) } })
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Details(profile: UserProfile) {
    Photos(profile.images)
    val age = remember(profile.dateOfBirth) {
        // Older versions could save an unfinished date
        if (BirthDate.toMillis(profile.dateOfBirth) == null) null else StringDateToAge().stringDateToAge(profile.dateOfBirth)
    }
    Text(listOfNotNull(profile.name, age).joinToString(), style = MaterialTheme.typography.headlineMedium)
    val distance = profile.distance?.let { stringResource(R.string.cards_distance, it.roundToInt()) }
    Fact(listOfNotNull(profile.locality.ifEmpty { null }, distance).joinToString(" · "))
    Fact(profile.gender)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (tag in profile.tags) {
            Text("#$tag", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer, CircleShape).padding(horizontal = 12.dp, vertical = 6.dp))
        }
    }
    Text(profile.description, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(bottom = 16.dp))
}

@Composable
private fun Fact(text: String) {
    if (text.isNotEmpty()) Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun Photos(photos: List<String>) {
    val pager = rememberPagerState { photos.size }
    Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(24.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
        if (photos.isEmpty()) Photo(null, stringResource(R.string.user_no_photo)) else HorizontalPager(pager) {
            Photo(photos[it].takeIf { address -> address != "default" }, stringResource(R.string.user_photo, it + 1, photos.size))
        }
        if (photos.size > 1) Dots(photos.size, pager.currentPage, Modifier.align(Alignment.BottomCenter).padding(16.dp))
    }
}

@Composable
private fun ReportDialog(name: String, onClose: () -> Unit, onSend: (String) -> Unit) {
    var message by rememberSaveable { mutableStateOf("") }
    AlertDialog(onDismissRequest = onClose,
            title = { Text(stringResource(R.string.user_report_title, name)) },
            text = { OutlinedTextField(message, { message = it }, label = { Text(stringResource(R.string.user_report_hint)) }, minLines = 3) },
            confirmButton = { TextButton(onClick = { onSend(message) }, enabled = message.isNotBlank()) { Text(stringResource(R.string.chat_send)) } },
            dismissButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) } })
}

@Preview
@Composable
private fun UserProfilePreview() = PinderTheme {
    UserProfileScreen(UserProfile("Adam", "Male", "01/01/1995", "Warsaw", "I like long walks.", 4.6, listOf("bike", "music"), emptyList()),
            Relation.CARD, UserProfileActions())
}
