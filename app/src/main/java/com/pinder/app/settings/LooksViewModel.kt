package com.pinder.app.settings

import androidx.lifecycle.ViewModel
import com.pinder.app.ui.look.Look
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

/** The look of the app, which is also needed around all screens. */
@HiltViewModel
class LooksViewModel @Inject constructor(private val phoneSettings: PhoneSettings) : ViewModel() {
    /** The chosen look. */
    val uiState: StateFlow<Look> = phoneSettings.look

    fun choose(look: Look) = phoneSettings.setLook(look)
}
