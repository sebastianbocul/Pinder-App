package com.pinder.app.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Velocity

/** Swiping past the last page inside this element does not change the tab of the main screen. */
fun Modifier.keepSwipes() = nestedScroll(object : NestedScrollConnection {
    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource) = available.copy(y = 0f)

    override suspend fun onPostFling(consumed: Velocity, available: Velocity) = available.copy(y = 0f)
})
