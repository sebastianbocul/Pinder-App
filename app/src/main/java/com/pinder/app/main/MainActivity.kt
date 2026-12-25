package com.pinder.app.main

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.common.isOnline
import com.pinder.app.settings.LooksViewModel
import com.pinder.app.ui.PinderTheme
import com.pinder.app.ui.drawBehindSystemBars
import dagger.hilt.android.AndroidEntryPoint

/** The only activity. Screens are changed inside [PinderApp]. */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private val looks: LooksViewModel by viewModels()
    private var chatToOpen by mutableStateOf<Route.Chat?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // After turning the phone the chat is already open, or closed on purpose
        if (savedInstanceState == null) chatToOpen = Route.Chat.from(intent)
        addOnNewIntentListener { chatToOpen = Route.Chat.from(it) }
        drawBehindSystemBars()
        setContent {
            val look by looks.uiState.collectAsStateWithLifecycle()
            val isOnline by remember { isOnline() }.collectAsStateWithLifecycle(initialValue = true)
            PinderTheme(look) {
                WithOfflineMessage(isOnline) { PinderApp(chatToOpen, onChatOpened = { chatToOpen = null }, onSignedOut = ::startAgain) }
            }
        }
    }

    /** Repositories live as long as the activity, so a new one knows nothing about the previous user. */
    private fun startAgain() =
            startActivity(Intent(this, MainActivity::class.java).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
}
