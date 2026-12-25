package com.pinder.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.ui.look.LookScreen
import com.pinder.app.ui.look.LookTitle

/**
 * A screen opened over another one.
 *
 * @param title next to the button which goes back
 * @param actions on the other side of the title
 * @param bottom always visible under [content]
 */
@Composable
fun ScreenWithBack(onBack: () -> Unit, title: @Composable () -> Unit, actions: @Composable RowScope.() -> Unit = {}, bottom: @Composable () -> Unit = {},
                   content: @Composable () -> Unit) = LookScreen {
    Scaffold(containerColor = Color.Transparent, contentColor = MaterialTheme.colorScheme.onBackground, bottomBar = bottom, topBar = {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)).padding(4.dp)) {
            IconButton(onClick = onBack) { Icon(painterResource(R.drawable.ic_back_arrow), stringResource(R.string.back)) }
            Box(Modifier.weight(1f).padding(horizontal = 8.dp)) { title() }
            actions()
        }
    }) { padding -> Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) { content() } }
}

@Composable
fun ScreenWithBack(title: String, onBack: () -> Unit, content: @Composable () -> Unit) =
        ScreenWithBack(onBack, title = { LookTitle(title, style = MaterialTheme.typography.headlineSmall) }, content = content)
