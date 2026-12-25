package com.pinder.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.models.MapUser
import com.pinder.app.ui.map.MapScreen
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.viewmodels.MapViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class LocationActivity : AppCompatActivity() {
    @Inject
    lateinit var mapViewModel: MapViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.argb(128, 0, 0, 0)))
        setContent {
            val me by mapViewModel.currentUser.collectAsStateWithLifecycle()
            val matches by mapViewModel.matches.collectAsStateWithLifecycle()
            PinderTheme { MapScreen(me, matches.orEmpty(), ::openProfile, ::openChat, onBack = { onBackPressedDispatcher.onBackPressed() }) }
        }
    }

    private fun openProfile(user: MapUser) =
            startActivity(Intent(this, UsersProfilesActivity::class.java).putExtra("userId", user.userId))

    private fun openChat(user: MapUser) =
            startActivity(Intent(this, ChatActivity::class.java)
                    .putExtra("matchId", user.userId)
                    .putExtra("matchName", user.name)
                    .putExtra("matchImageUrl", user.profileImageUrl)
                    .putExtra("fromActivity", "LocationActivity"))
}
