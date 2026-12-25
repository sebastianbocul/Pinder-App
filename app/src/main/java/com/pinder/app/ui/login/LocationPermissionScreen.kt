package com.pinder.app.ui.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.ui.RainbowText
import com.pinder.app.ui.theme.PinderTheme

/** @param isDenied after two refusals Android does not ask any more, and only the settings are left */
@Composable
fun LocationPermissionScreen(isDenied: Boolean, onAllow: () -> Unit, onOpenSettings: () -> Unit) =
        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                    modifier = Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp)) {
                Image(painterResource(R.drawable.ic_request_location), null, Modifier.size(140.dp))
                RainbowText(stringResource(R.string.location_title))
                Text(stringResource(if (isDenied) R.string.location_denied else R.string.location_reason), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                Button(onClick = onAllow, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.location_allow)) }
                if (isDenied) TextButton(onClick = onOpenSettings) { Text(stringResource(R.string.location_settings)) }
            }
        }

@Preview
@Composable
private fun LocationPermissionPreview() = PinderTheme { LocationPermissionScreen(true, {}, {}) }
