package com.pinder.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.pinder.app.R

@Composable
fun AnswerButtons(modifier: Modifier = Modifier, onAnswer: (isLiked: Boolean) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(48.dp, Alignment.CenterHorizontally),
            modifier = modifier.fillMaxWidth()) {
        AnswerButton(R.drawable.ic_close_black_24dp, stringResource(R.string.cards_dislike), MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.colorScheme.onSurfaceVariant) { onAnswer(false) }
        AnswerButton(R.drawable.ic_favorite, stringResource(R.string.cards_like), MaterialTheme.colorScheme.secondary,
                MaterialTheme.colorScheme.onSecondary) { onAnswer(true) }
    }
}

@Composable
private fun AnswerButton(icon: Int, description: String, color: Color, contentColor: Color, onClick: () -> Unit) =
        Surface(onClick = onClick, shape = CircleShape, color = color, contentColor = contentColor, shadowElevation = 2.dp, modifier = Modifier.size(68.dp)) {
            Icon(painterResource(icon), description, Modifier.padding(18.dp))
        }
