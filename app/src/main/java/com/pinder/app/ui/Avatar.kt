package com.pinder.app.ui

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import coil3.compose.AsyncImage
import com.pinder.app.R

/** A round picture of a user. Users without one have "default" in the database. */
@Composable
fun Avatar(imageUrl: String?, size: Dp, modifier: Modifier = Modifier) {
    val placeholder = painterResource(R.drawable.ic_profile_hq)
    AsyncImage(
            model = imageUrl.takeIf { it != "default" },
            contentDescription = null,
            placeholder = placeholder,
            error = placeholder,
            fallback = placeholder,
            contentScale = ContentScale.Crop,
            modifier = modifier.size(size).clip(CircleShape))
}
