package com.pinder.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.pinder.app.R
import com.pinder.app.ui.keepSwipes
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.viewmodels.ProfileText
import com.pinder.app.viewmodels.ProfileViewModel.Companion.MAX_DESCRIPTION_LENGTH

/** What can be done with photos, which are chosen by their position. */
class PhotoActions(val onAdd: () -> Unit, val onDelete: (Int) -> Unit, val onMakeMain: (Int) -> Unit)

/**
 * @param text null until it is loaded
 * @param photos addresses, from the main photo; null until they are loaded
 */
@Composable
fun ProfileScreen(text: ProfileText?, photos: List<String>?, isPhotoSent: Boolean, photoActions: PhotoActions,
                  onEditName: (String) -> Unit, onEditDescription: (String) -> Unit) {
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        if (text == null || photos == null) {
            Box(contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Surface
        }
        Column(verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.imePadding().verticalScroll(rememberScrollState()).padding(16.dp)) {
            Photos(photos, isPhotoSent, photoActions)
            val isNameMissing = text.name.isBlank()
            OutlinedTextField(value = text.name, onValueChange = onEditName, singleLine = true,
                    label = { Text(stringResource(R.string.profile_name)) },
                    isError = isNameMissing,
                    supportingText = if (isNameMissing) ({ Text(stringResource(R.string.profile_name_empty)) }) else null,
                    modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = text.description, onValueChange = onEditDescription, minLines = 3,
                    label = { Text(stringResource(R.string.profile_description)) },
                    supportingText = { Text("${text.description.length}/$MAX_DESCRIPTION_LENGTH") },
                    modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun Photos(photos: List<String>, isPhotoSent: Boolean, actions: PhotoActions) {
    val pager = rememberPagerState { photos.size }
    var shownPhotos by remember { mutableStateOf(photos) }
    var isDeleting by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(photos) {
        if (photos == shownPhotos) return@LaunchedEffect
        // Shows the added photo, or the main one after other changes
        pager.scrollToPage(if (photos.size > shownPhotos.size) photos.lastIndex else 0)
        shownPhotos = photos
    }
    val position = pager.currentPage
    Box(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(24.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
        if (photos.isEmpty()) Photo(null) else HorizontalPager(pager, Modifier.keepSwipes()) { Photo(photos[it]) }
        if (photos.isNotEmpty() && position == 0) {
            Text(stringResource(R.string.profile_main_photo), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(16.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                            .padding(horizontal = 12.dp, vertical = 6.dp))
        }
        if (photos.size > 1) Dots(photos.size, position, Modifier.align(Alignment.BottomCenter).padding(16.dp))
        if (isPhotoSent) CircularProgressIndicator(Modifier.align(Alignment.Center))
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Button(onClick = actions.onAdd, enabled = !isPhotoSent) { Text(stringResource(R.string.profile_add_photo)) }
        if (photos.isNotEmpty()) TextButton(onClick = { isDeleting = true }, enabled = !isPhotoSent) { Text(stringResource(R.string.profile_delete_photo)) }
        if (position > 0) TextButton(onClick = { actions.onMakeMain(position) }, enabled = !isPhotoSent) { Text(stringResource(R.string.profile_make_main)) }
    }
    if (isDeleting) {
        AlertDialog(onDismissRequest = { isDeleting = false },
                title = { Text(stringResource(R.string.profile_delete_question)) },
                text = { Text(stringResource(R.string.profile_delete_details)) },
                confirmButton = {
                    TextButton(onClick = {
                        isDeleting = false
                        actions.onDelete(position)
                    }) { Text(stringResource(R.string.profile_delete_photo)) }
                },
                dismissButton = { TextButton(onClick = { isDeleting = false }) { Text(stringResource(R.string.cancel)) } })
    }
}

@Composable
private fun Photo(address: String?) {
    val placeholder = painterResource(R.drawable.ic_profile_hq)
    AsyncImage(model = address, contentDescription = stringResource(R.string.profile_photo), placeholder = placeholder, error = placeholder,
            fallback = placeholder, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
}

@Composable
private fun Dots(count: Int, position: Int, modifier: Modifier) =
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = modifier.background(MaterialTheme.colorScheme.background.copy(alpha = 0.8f), CircleShape).padding(8.dp)) {
            repeat(count) {
                val color = if (it == position) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                Box(Modifier.size(8.dp).background(color, CircleShape))
            }
        }

@Preview
@Composable
private fun ProfilePreview() = PinderTheme {
    ProfileScreen(ProfileText("Ania", "Runs slowly, talks quickly"), listOf("", ""), false, PhotoActions({}, {}, {}), {}, {})
}
