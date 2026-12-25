package com.pinder.app.userprofile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.pinder.app.R
import com.pinder.app.common.BirthDate
import com.pinder.app.common.StringDateToAge
import com.pinder.app.ui.Dots
import com.pinder.app.ui.MessageDialog
import com.pinder.app.ui.Photo
import com.pinder.app.ui.PinderTheme
import com.pinder.app.ui.ScreenWithBack
import com.pinder.app.ui.look.AnswerButtons
import com.pinder.app.ui.look.LocalLook
import com.pinder.app.ui.look.LookOutlinedButton
import com.pinder.app.ui.look.LookPanel
import com.pinder.app.ui.look.LookTitle
import com.pinder.app.ui.look.framed
import kotlin.math.roundToInt

/** What can be done with the person. */
enum class Relation { ME, NOBODY, CARD, MATCH }

class UserProfileActions(
        val onBack: () -> Unit = {},
        val onAnswer: (isLiked: Boolean) -> Unit = {},
        val onUnmatch: () -> Unit = {},
        val onBlock: () -> Unit = {},
        val onReport: (message: String) -> Unit = {})

/** @param profile null until it is loaded */
@Composable
fun UserProfileScreen(profile: UserProfile?, relation: Relation, actions: UserProfileActions) {
    var isReporting by rememberSaveable { mutableStateOf(false) }
    var isBlocking by rememberSaveable { mutableStateOf(false) }
    var isUnmatching by rememberSaveable { mutableStateOf(false) }
    ScreenWithBack(actions.onBack, title = {},
            actions = {
                if (relation != Relation.ME) {
                    TextButton(onClick = { isBlocking = true }) { Text(stringResource(R.string.user_block)) }
                    TextButton(onClick = { isReporting = true }) { Text(stringResource(R.string.user_report)) }
                }
            },
            bottom = {
                val modifier = Modifier.navigationBarsPadding().padding(16.dp)
                when (relation) {
                    Relation.CARD -> AnswerButtons(modifier, actions.onAnswer)
                    Relation.MATCH -> LookOutlinedButton(onClick = { isUnmatching = true }, modifier.fillMaxWidth()) { Text(stringResource(R.string.user_unmatch)) }
                    else -> {}
                }
            }) {
        if (profile == null) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        } else {
            PhotosAndDetails(profile)
        }
    }
    val name = profile?.name.orEmpty()
    if (isReporting) {
        var alsoBlock by rememberSaveable { mutableStateOf(true) }
        MessageDialog(stringResource(R.string.user_report_title, name), stringResource(R.string.user_report_hint), onClose = { isReporting = false },
                option = { Option(stringResource(R.string.user_report_and_block), alsoBlock, onChange = { alsoBlock = it }) }) {
            isReporting = false
            actions.onReport(it)
            if (alsoBlock) actions.onBlock()
        }
    }
    if (isBlocking) {
        Question(stringResource(R.string.user_block_title, name), stringResource(R.string.user_block_details), stringResource(R.string.user_block),
                onClose = { isBlocking = false }, onConfirm = actions.onBlock)
    }
    if (isUnmatching) {
        Question(stringResource(R.string.user_unmatch_title, name), stringResource(R.string.user_unmatch_details), stringResource(R.string.user_unmatch),
                onClose = { isUnmatching = false }, onConfirm = actions.onUnmatch)
    }
}

@Composable
private fun Option(text: String, isChosen: Boolean, onChange: (Boolean) -> Unit) =
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().toggleable(isChosen, role = Role.Checkbox, onValueChange = onChange)) {
            Checkbox(isChosen, onCheckedChange = null, Modifier.padding(12.dp))
            Text(text)
        }

@Composable
private fun Question(title: String, details: String, answer: String, onClose: () -> Unit, onConfirm: () -> Unit) =
        AlertDialog(onDismissRequest = onClose, title = { Text(title) }, text = { Text(details) },
                confirmButton = {
                    TextButton(onClick = {
                        onClose()
                        onConfirm()
                    }) { Text(answer) }
                },
                dismissButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) } })

/** Next to each other when the phone lies on its side, because one under another only a part of the photo would fit. */
@Composable
private fun PhotosAndDetails(profile: UserProfile) = BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
    val space = Arrangement.spacedBy(12.dp)
    if (maxWidth > maxHeight) Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        Photos(profile.images, Modifier.size(min(this@BoxWithConstraints.maxHeight, this@BoxWithConstraints.maxWidth / 2)))
        Column(verticalArrangement = space, modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) { Details(profile) }
    } else Column(verticalArrangement = space, modifier = Modifier.verticalScroll(rememberScrollState())) {
        Photos(profile.images, Modifier.fillMaxWidth().aspectRatio(1f))
        Details(profile)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Details(profile: UserProfile) {
    val age = remember(profile.dateOfBirth) {
        // Older versions could save an unfinished date
        if (BirthDate.toMillis(profile.dateOfBirth) == null) null else StringDateToAge().stringDateToAge(profile.dateOfBirth)
    }
    LookTitle(listOfNotNull(profile.name, age).joinToString())
    val distance = profile.distance?.let { stringResource(R.string.cards_distance, it.roundToInt()) }
    Fact(listOfNotNull(profile.locality.ifEmpty { null }, distance).joinToString(" · "))
    Fact(profile.gender)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (tag in profile.tags) {
            Text("#$tag", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer, CircleShape).padding(horizontal = 12.dp, vertical = 6.dp))
        }
    }
    if (profile.description.isNotBlank()) LookPanel(Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        Text(profile.description, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(18.dp))
    }
}

@Composable
private fun Fact(text: String) {
    if (text.isNotEmpty()) Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun Photos(photos: List<String>, modifier: Modifier) {
    val pager = rememberPagerState { photos.size }
    val shape = LocalLook.current.panel
    Box(modifier.clip(shape).background(MaterialTheme.colorScheme.surfaceVariant).framed(shape)) {
        if (photos.isEmpty()) Photo(null, stringResource(R.string.user_no_photo)) else HorizontalPager(pager) {
            Photo(photos[it].takeIf { address -> address != "default" }, stringResource(R.string.user_photo, it + 1, photos.size))
        }
        if (photos.size > 1) Dots(photos.size, pager.currentPage, Modifier.align(Alignment.BottomCenter).padding(16.dp))
    }
}

@Preview
@Composable
private fun UserProfilePreview() = PinderTheme {
    UserProfileScreen(UserProfile("Adam", "Male", "01/01/1995", "Warsaw", "I like long walks.", 4.6, listOf("bike", "music"), emptyList()),
            Relation.CARD, UserProfileActions())
}
