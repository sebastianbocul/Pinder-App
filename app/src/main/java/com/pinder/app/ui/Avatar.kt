package com.pinder.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.pinder.app.R
import com.pinder.app.ui.look.LocalLook

/** A picture of a user in the shape of the look. Users without one have "default" in the database. */
@Composable
fun Avatar(imageUrl: String?, size: Dp, modifier: Modifier = Modifier) {
    val placeholder = painterResource(R.drawable.ic_profile_hq)
    val shape = LocalLook.current.avatar
    // Looks with lines have them around pictures too, but thinner than around big things
    val line = if (LocalLook.current.frame > 0.dp) (size / 26).coerceIn(1.dp, 5.dp) else 0.dp
    Box(modifier.size(size).background(MaterialTheme.colorScheme.primary, shape).padding(line)) {
        AsyncImage(
                model = imageUrl.takeIf { it != "default" },
                contentDescription = null,
                placeholder = placeholder,
                error = placeholder,
                fallback = placeholder,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size).clip(shape))
    }
}
