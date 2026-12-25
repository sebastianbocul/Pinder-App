package com.pinder.app.ui.look

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pinder.app.R

/** Two answers for a person. Screen readers call them the same in every look. */
@Composable
fun AnswerButtons(modifier: Modifier = Modifier, onAnswer: (isLiked: Boolean) -> Unit) {
    val look = LocalLook.current
    val colors = MaterialTheme.colorScheme
    val no = inLook(stringResource(look.no))
    val yes = inLook(stringResource(look.yes))
    when (look.answers) {
        Answers.APART -> Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically, modifier = modifier.fillMaxWidth()) {
            Answer(false, onAnswer, colors.surfaceVariant, colors.onSurface, look.button, Modifier.weight(1f)) { Words(no) }
            Answer(true, onAnswer, colors.secondary, colors.onSecondary, look.button, Modifier.weight(1.5f)) {
                ShapeIcon(look.yesShape, colors.onSecondary, 24.dp)
                Words(yes)
            }
        }
        Answers.HALVES -> Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = modifier.fillMaxWidth()) {
            Answer(false, onAnswer, colors.surfaceVariant, colors.onSurface, look.button, Modifier.weight(1f)) {
                Icon(painterResource(R.drawable.ic_back_arrow), null, Modifier.size(20.dp))
                Words(no)
            }
            Answer(true, onAnswer, colors.primary, colors.onPrimary, look.button, Modifier.weight(1f)) {
                Words(yes)
                ShapeIcon(look.yesShape, colors.onPrimary, 20.dp)
            }
        }
        Answers.SENTENCES -> Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier.fillMaxWidth()) {
            Answer(true, onAnswer, colors.primary, colors.onPrimary, look.button, Modifier.fillMaxWidth(), height = 50.dp) {
                ShapeIcon(look.yesShape, colors.onPrimary, 18.dp)
                Words(yes)
            }
            Answer(false, onAnswer, colors.background, colors.onSurface, look.button, Modifier.fillMaxWidth(), height = 50.dp) { Words(no) }
        }
    }
}

@Composable
private fun Words(text: String) = Text(text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, maxLines = 2)

@Composable
private fun Answer(isLiked: Boolean, onAnswer: (Boolean) -> Unit, color: Color, contentColor: Color, shape: Shape, modifier: Modifier, height: Dp = 60.dp,
                   content: @Composable () -> Unit) {
    val description = stringResource(if (isLiked) R.string.cards_like else R.string.cards_dislike)
    Surface(onClick = { onAnswer(isLiked) }, modifier.heightIn(min = height).semantics { contentDescription = description },
            shape = shape, color = color, contentColor = contentColor, border = frame()) {
        Box(Modifier.clearAndSetSemantics {}.padding(horizontal = 12.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) { content() }
        }
    }
}
