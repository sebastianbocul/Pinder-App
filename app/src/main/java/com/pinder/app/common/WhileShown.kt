package com.pinder.app.common

import kotlinx.coroutines.flow.SharingStarted

/** Keeps the state of a screen ready while the phone is being turned, but not in the background. */
val whileShown = SharingStarted.WhileSubscribed(5_000)
