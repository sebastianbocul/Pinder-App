package com.pinder.app.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.ui.PinderTheme
import kotlinx.coroutines.delay

/** A phone changing from Wi-Fi to the mobile network is offline only for a moment. */
internal const val SHOWN_AFTER = 2_000L

/** Says above every screen that there is no internet. */
@Composable
fun WithOfflineMessage(isOnline: Boolean, content: @Composable () -> Unit) {
    var isShown by remember { mutableStateOf(false) }
    LaunchedEffect(isOnline) {
        if (!isOnline) delay(SHOWN_AFTER)
        isShown = !isOnline
    }
    Column {
        AnimatedVisibility(isShown) {
            Text(stringResource(R.string.offline), style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant)
                            .statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp))
        }
        // The message already leaves a place for the clock and the battery
        Box(Modifier.weight(1f).then(if (isShown) Modifier.consumeWindowInsets(WindowInsets.statusBars) else Modifier)) { content() }
    }
}

@Preview
@Composable
private fun OfflinePreview() = PinderTheme { WithOfflineMessage(isOnline = false) { Text("Matches") } }
