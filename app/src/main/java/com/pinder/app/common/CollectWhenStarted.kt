package com.pinder.app.common

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/** For what is not drawn by Compose, such as closing the screen. Waits while the screen is not visible. */
fun <T> Flow<T>.collectWhenStarted(owner: LifecycleOwner, action: (T) -> Unit) {
    owner.lifecycleScope.launch {
        owner.repeatOnLifecycle(Lifecycle.State.STARTED) { collect { action(it) } }
    }
}
