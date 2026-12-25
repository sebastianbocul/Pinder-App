package com.pinder.app.chat

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.common.Resource
import com.pinder.app.common.SharedPreferencesHelper
import com.pinder.app.main.MainActivity
import com.pinder.app.ui.PinderTheme
import com.pinder.app.userprofile.UsersProfilesActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ChatActivity : AppCompatActivity() {
    @Inject
    lateinit var chatViewModel: ChatViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val matchId = requireNotNull(intent.getStringExtra("matchId")) { "Whose chat should be opened?" }
        val matchName = intent.getStringExtra("matchName").orEmpty()
        val matchImageUrl = intent.getStringExtra("matchImageUrl")
        val messages = chatViewModel.getMessages(matchId, matchImageUrl, SharedPreferencesHelper.getCurrentProfilePicture(this))

        // Opened from a notification there is no screen to go back to
        if (intent.getStringExtra("fromActivity") == "notification") {
            onBackPressedDispatcher.addCallback(this) { openMatches() }
        }
        enableEdgeToEdge(
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.argb(128, 0, 0, 0)))
        setContent {
            val chat by messages.collectAsStateWithLifecycle()
            PinderTheme {
                ChatScreen(
                        name = matchName,
                        imageUrl = matchImageUrl,
                        status = chat?.status ?: Resource.Status.LOADING,
                        // The repository adds messages to the same list, in which Compose does not see changes
                        messages = chat?.data.orEmpty().toList(),
                        onSend = { chatViewModel.sendMessage(it) },
                        onOpenProfile = { openProfile(matchId) },
                        onBack = { onBackPressedDispatcher.onBackPressed() })
            }
        }
    }

    private fun openProfile(matchId: String) {
        startActivity(Intent(this, UsersProfilesActivity::class.java)
                .putExtra("userId", matchId)
                .putExtra("fromActivity", "ChatActivity"))
    }

    private fun openMatches() {
        startActivity(Intent(this, MainActivity::class.java).putExtra("fromActivity", "chatActivity"))
        finish()
    }
}
