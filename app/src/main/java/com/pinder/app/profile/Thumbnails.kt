package com.pinder.app.profile

import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.pinder.app.R
import com.pinder.app.profile.ProfileViewModel.Companion.MAX_PHOTOS
import com.pinder.app.ui.Photo
import kotlin.math.max
import kotlin.math.roundToInt

private val SPACE = 8.dp

/** All photos in one row. A held one can be dragged to another place; a screen reader has actions for it. */
@Composable
internal fun Thumbnails(photos: List<String>, shown: Int, canMove: Boolean, onShow: (Int) -> Unit, onMove: (from: Int, to: Int) -> Unit) {
    var dragged by remember(photos) { mutableStateOf<Int?>(null) }
    var distance by remember(photos) { mutableFloatStateOf(0f) }
    var width by remember { mutableIntStateOf(0) }
    val space = with(LocalDensity.current) { SPACE.toPx() }
    val move by rememberUpdatedState(onMove)

    // Functions, because the finger moves faster than the screen is drawn
    fun step() = width + space

    fun target() = dragged?.let { (it + (distance / step()).roundToInt()).coerceIn(photos.indices) }

    /** How far the photo is from its place, counted in places. */
    fun shift(position: Int): Float {
        val from = dragged ?: return 0f
        val to = target() ?: return 0f
        return when (position) {
            from -> distance / step()
            in from + 1..to -> -1f
            in to..<from -> 1f
            else -> 0f
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(SPACE), modifier = Modifier.fillMaxWidth()) {
        photos.forEachIndexed { position, photo ->
            val earlier = stringResource(R.string.profile_photo_earlier)
            val later = stringResource(R.string.profile_photo_later)
            val shape = RoundedCornerShape(12.dp)
            Box(Modifier.weight(1f).aspectRatio(1f).onSizeChanged { width = it.width }
                    .zIndex(if (position == dragged) 1f else 0f)
                    .graphicsLayer {
                        translationX = shift(position) * step()
                        val scale = if (position == dragged) 1.1f else 1f
                        scaleX = scale
                        scaleY = scale
                    }
                    .clip(shape).border(if (position == shown) 3.dp else 0.dp, if (position == shown) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant, shape)
                    .semantics {
                        if (canMove) customActions = listOfNotNull(
                                CustomAccessibilityAction(earlier) { onMove(position, position - 1); true }.takeIf { position > 0 },
                                CustomAccessibilityAction(later) { onMove(position, position + 1); true }.takeIf { position < photos.lastIndex })
                    }
                    .pointerInput(photos, canMove) {
                        if (canMove) detectDragGesturesAfterLongPress(
                                onDragStart = {
                                    dragged = position
                                    distance = 0f
                                },
                                onDragEnd = {
                                    target()?.takeIf { it != position }?.let { move(position, it) }
                                    dragged = null
                                },
                                onDragCancel = { dragged = null }) { change, amount ->
                            change.consume()
                            distance += amount.x
                        }
                    }
                    .selectable(position == shown) { onShow(position) }) {
                Photo(photo, stringResource(R.string.profile_photo_number, position + 1))
            }
        }
        repeat(max(0, MAX_PHOTOS - photos.size)) { Spacer(Modifier.weight(1f)) }
    }
}
