package com.pinder.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.core.content.IntentCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.models.Card
import com.pinder.app.models.UserProfile
import com.pinder.app.models.toProfile
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.ui.userprofile.Relation
import com.pinder.app.ui.userprofile.UserProfileActions
import com.pinder.app.ui.userprofile.UserProfileScreen
import com.pinder.app.viewmodels.ReportViewModel
import com.pinder.app.viewmodels.UserProfileViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@AndroidEntryPoint
class UsersProfilesActivity : AppCompatActivity() {
    @Inject
    lateinit var userProfileViewModel: UserProfileViewModel

    @Inject
    lateinit var reportViewModel: ReportViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The cards already have the whole profile, other screens pass only the id
        val card = IntentCompat.getParcelableExtra(intent, "user", Card::class.java)
        val userId = requireNotNull(intent.getStringExtra("userId") ?: card?.userId) { "Whose profile should be opened?" }
        val isMe = userId == userProfileViewModel.currentUserId
        val profiles: StateFlow<UserProfile?> = if (card != null) MutableStateFlow(card.toProfile()) else userProfileViewModel.getProfile(userId)
        val matches: StateFlow<Boolean?> = if (isMe) MutableStateFlow(false) else userProfileViewModel.isMatch(userId)
        val actions = UserProfileActions(
                onBack = { onBackPressedDispatcher.onBackPressed() },
                onAnswer = { answer(userId, it) },
                onUnmatch = { unmatch(userId) },
                onReport = {
                    if (reportViewModel.reportUser(userId, it)) Toast.makeText(this, R.string.user_reported, Toast.LENGTH_SHORT).show()
                })
        enableEdgeToEdge(
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                SystemBarStyle.light(Color.TRANSPARENT, Color.argb(128, 0, 0, 0)))
        setContent {
            val profile by profiles.collectAsStateWithLifecycle()
            val isMatch by matches.collectAsStateWithLifecycle()
            val relation = when {
                isMe -> Relation.ME
                isMatch == true -> Relation.MATCH
                // Only the cards wait for an answer; a chat or the map does not
                card != null -> Relation.CARD
                else -> Relation.NOBODY
            }
            PinderTheme { UserProfileScreen(profile, relation, actions) }
        }
    }

    private fun answer(userId: String, isLiked: Boolean) {
        setResult(RESULT_OK, Intent().putExtra(USER_ID, userId).putExtra(IS_LIKED, isLiked))
        finish()
    }

    private fun unmatch(userId: String) {
        userProfileViewModel.unmatch(userId)
        // Also closes the chat or map this screen was opened from
        startActivity(Intent(this, MainFragmentManager::class.java)
                .setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
    }

    companion object {
        /** The answer returned to the cards. */
        const val USER_ID = "userId"
        const val IS_LIKED = "isLiked"
    }
}
