package com.pinder.app.ui.cards

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Velocity
import kotlin.math.abs
import kotlin.math.sign

/** Where the card is while it is dragged or flies away. */
@Stable
class SwipeState {
    private val position = Animatable(Offset.Zero, Offset.VectorConverter)
    private var isLeaving by mutableStateOf(false)
    var width by mutableFloatStateOf(1f)
    val offset get() = position.value

    /** From -1, a certain dislike, to 1, a certain like. */
    val progress get() = (offset.x / (width * ENOUGH_TO_ANSWER)).coerceIn(-1f, 1f)

    suspend fun drag(change: Offset) {
        if (!isLeaving) position.snapTo(position.value + change)
    }

    /** Returns whether the user is liked, or null when the card was not moved far enough and comes back. */
    suspend fun release(velocity: Velocity): Boolean? {
        if (isLeaving) return null
        val target = offset.x + velocity.x * FLING_SECONDS
        // A quick movement back means that the user changed their mind
        if (abs(target) > width * ENOUGH_TO_ANSWER && sign(target) == sign(offset.x)) {
            val isLiked = target > 0
            return if (leave(isLiked)) isLiked else null
        }
        position.animateTo(Offset.Zero)
        return null
    }

    /** Returns false when the card is already leaving, so that one card does not get two answers. */
    suspend fun leave(toTheRight: Boolean): Boolean {
        if (isLeaving) return false
        isLeaving = true
        position.animateTo(Offset(if (toTheRight) width * 1.6f else -width * 1.6f, offset.y), tween(durationMillis = 280))
        return true
    }

    private companion object {
        const val ENOUGH_TO_ANSWER = 0.3f
        const val FLING_SECONDS = 0.15f
    }
}
