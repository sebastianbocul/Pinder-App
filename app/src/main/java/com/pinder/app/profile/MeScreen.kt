package com.pinder.app.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.ui.Avatar
import com.pinder.app.ui.PinderTheme

/** With fewer photos the screen encourages to add more. */
private const val ENOUGH_PHOTOS = 3

@Composable
fun MeScreen(state: MeUiState, onEdit: () -> Unit, onOpenSettings: () -> Unit) =
        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                    modifier = Modifier.verticalScroll(rememberScrollState()).padding(24.dp)) {
                Avatar(state.photos?.firstOrNull(), 168.dp)
                Text(listOfNotNull(state.name.ifEmpty { null }, state.age).joinToString(), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                Button(onClick = onEdit, modifier = Modifier.fillMaxWidth()) { Content(R.drawable.ic_edit, stringResource(R.string.me_edit)) }
                OutlinedButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) {
                    Content(R.drawable.ic_settings_black_24dp, stringResource(R.string.settings))
                }
                if (state.photos != null && state.photos.size < ENOUGH_PHOTOS) {
                    Text(stringResource(R.string.me_add_photos), color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
            }
        }

@Composable
private fun Content(icon: Int, text: String) = Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 6.dp)) {
    Icon(painterResource(icon), null, Modifier.size(20.dp))
    Spacer(Modifier.width(10.dp))
    Text(text, style = MaterialTheme.typography.titleMedium)
}

@Preview
@Composable
private fun MePreview() = PinderTheme { MeScreen(MeUiState("Ania", 29, listOf("")), {}, {}) }
