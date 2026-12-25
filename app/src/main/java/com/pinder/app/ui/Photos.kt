package com.pinder.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.pinder.app.R

/** A photo which fills its place. Without an address, or when it cannot be loaded, shows a picture of nobody. */
@Composable
fun Photo(address: String?, description: String) {
    val placeholder = painterResource(R.drawable.ic_profile_hq)
    AsyncImage(model = address, contentDescription = description, placeholder = placeholder, error = placeholder,
            fallback = placeholder, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
}

/** Shows which of the photos is visible. */
@Composable
fun Dots(count: Int, position: Int, modifier: Modifier) =
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = modifier.background(MaterialTheme.colorScheme.background.copy(alpha = 0.8f), CircleShape).padding(8.dp)) {
            repeat(count) {
                val color = if (it == position) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                Box(Modifier.size(8.dp).background(color, CircleShape))
            }
        }
