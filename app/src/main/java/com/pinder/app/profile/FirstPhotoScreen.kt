package com.pinder.app.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.ui.Photo
import com.pinder.app.ui.PinderTheme
import com.pinder.app.ui.look.LocalLook
import com.pinder.app.ui.look.LookButton
import com.pinder.app.ui.look.LookScreen
import com.pinder.app.ui.look.LookTitle
import com.pinder.app.ui.look.framed

/** @param photo address of the added photo, or null when there is none yet */
@Composable
fun FirstPhotoScreen(photo: String?, isPhotoSent: Boolean, onChoose: () -> Unit, onDone: () -> Unit) =
        LookScreen {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                    modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp)) {
                val shape = LocalLook.current.panel
                Box(Modifier.size(240.dp).clip(shape).background(MaterialTheme.colorScheme.surfaceVariant).framed(shape), contentAlignment = Alignment.Center) {
                    Photo(photo, stringResource(R.string.profile_photo))
                    if (isPhotoSent) CircularProgressIndicator()
                }
                LookTitle(stringResource(R.string.first_photo_title))
                Text(stringResource(if (photo == null) R.string.first_photo_reason else R.string.first_photo_added),
                        style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                if (photo == null) {
                    LookButton(onClick = onChoose, enabled = !isPhotoSent, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.first_photo_choose)) }
                    TextButton(onClick = onDone, enabled = !isPhotoSent) { Text(stringResource(R.string.notifications_skip)) }
                } else {
                    LookButton(onClick = onDone, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.first_photo_continue)) }
                }
            }
        }

@Preview
@Composable
private fun FirstPhotoPreview() = PinderTheme { FirstPhotoScreen(null, false, {}, {}) }
