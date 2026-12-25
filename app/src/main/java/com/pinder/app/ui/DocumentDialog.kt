package com.pinder.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import com.pinder.app.R

/** @param text in HTML */
enum class Document(@param:StringRes val title: Int, @param:StringRes val text: Int) {
    PRIVACY(R.string.settings_privacy, R.string.privacy_policy),
    TERMS(R.string.settings_terms, R.string.terms_conditions),
    LICENCES(R.string.settings_licences, R.string.licences)
}

@Composable
fun DocumentDialog(document: Document, onClose: () -> Unit) {
    val html = stringResource(document.text)
    val linkColor = MaterialTheme.colorScheme.primary
    val text = remember(html, linkColor) {
        // Compose leaves no space between paragraphs
        AnnotatedString.fromHtml(html.replace("</p>", "<br>&nbsp;</p>"), TextLinkStyles(SpanStyle(linkColor, textDecoration = TextDecoration.Underline)))
    }
    AlertDialog(onDismissRequest = onClose,
            title = { Text(stringResource(document.title)) },
            text = { Text(text, Modifier.verticalScroll(rememberScrollState())) },
            confirmButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.ok)) } })
}

@Preview
@Composable
private fun DocumentPreview() = PinderTheme { DocumentDialog(Document.LICENCES, onClose = {}) }
