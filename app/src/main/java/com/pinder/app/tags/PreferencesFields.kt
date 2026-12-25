package com.pinder.app.tags

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pinder.app.R
import com.pinder.app.ui.look.LocalLook
import com.pinder.app.ui.look.Look
import com.pinder.app.ui.look.LookShapes
import com.pinder.app.ui.look.ShapeIcon
import kotlin.math.roundToInt

/** Gender, age and distance, one under another. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreferencesFields(preferences: Preferences, onChange: (Preferences) -> Unit) {
    Label(stringResource(R.string.tag_looking_for))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
        for (gender in Preferences.GENDERS) {
            FilterChip(selected = gender == preferences.gender, onClick = { onChange(preferences.copy(gender = gender)) }, label = { Text(gender) })
        }
    }
    val age = stringResource(R.string.tag_age, preferences.ageMin, preferences.ageMax)
    Label(age)
    RangeSlider(value = preferences.ageMin.toFloat()..preferences.ageMax.toFloat(),
            valueRange = Preferences.MIN_AGE.toFloat()..Preferences.MAX_AGE.toFloat(),
            onValueChange = { onChange(preferences.copy(ageMin = it.start.roundToInt(), ageMax = it.endInclusive.roundToInt())) },
            modifier = Modifier.semantics { contentDescription = age })
    val distance = stringResource(R.string.tag_distance, distanceText(preferences.distance?.toString() ?: ANY_DISTANCE))
    Label(distance)
    Slider(value = (preferences.distance ?: Preferences.MAX_DISTANCE).toFloat(), valueRange = 1f..Preferences.MAX_DISTANCE.toFloat(),
            onValueChange = { moved -> onChange(preferences.copy(distance = moved.roundToInt().takeIf { it < Preferences.MAX_DISTANCE })) },
            thumb = { if (LocalLook.current == Look.CLOSER) HeartThumb() else SliderDefaults.Thumb(remember { MutableInteractionSource() }) },
            modifier = Modifier.semantics { contentDescription = distance })
}

@Composable
private fun HeartThumb() = Box(Modifier.size(34.dp).background(MaterialTheme.colorScheme.background, CircleShape), contentAlignment = Alignment.Center) {
    ShapeIcon(LookShapes.Heart, MaterialTheme.colorScheme.primary, 22.dp)
}

@Composable
private fun Label(text: String) = Text(text, style = MaterialTheme.typography.titleSmall)
