package com.pinder.app.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView

/** Leaves swipes to this element. Otherwise a quick movement changes the tab of the main screen. */
@Composable
fun Modifier.keepSwipes(): Modifier {
    val tabs = LocalView.current.parent
    return pointerInput(tabs) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            tabs?.requestDisallowInterceptTouchEvent(true)
        }
    }
}
