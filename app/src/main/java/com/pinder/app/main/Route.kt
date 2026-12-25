package com.pinder.app.main

import android.content.Intent
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** A place in the app. Android saves the opened ones, so they hold only what is needed to load the rest. */
@Serializable
sealed interface Route : NavKey {
    /** Also decides where somebody who has signed in before goes. */
    @Serializable
    data object Login : Route

    /** @param withEmail whether an account has to be created too */
    @Serializable
    data class Registration(val withEmail: Boolean) : Route

    /** Right after the registration. */
    @Serializable
    data object FirstPhoto : Route

    @Serializable
    data object LocationPermission : Route

    @Serializable
    data class Main(val firstTab: Tab) : Route

    @Serializable
    data object EditProfile : Route

    @Serializable
    data object Settings : Route

    /** How the app looks. */
    @Serializable
    data object Looks : Route

    /** People I blocked. */
    @Serializable
    data object Blocked : Route

    /** @param isOnCard whether the person waits for my answer */
    @Serializable
    data class Profile(val userId: String, val isOnCard: Boolean) : Route

    @Serializable
    data class Chat(val matchId: String, val name: String, val imageUrl: String?) : Route {
        /** For opening the chat from outside the app. */
        fun putInto(intent: Intent) {
            intent.putExtra(MATCH_ID, matchId)
            intent.putExtra(NAME, name)
            intent.putExtra(IMAGE_URL, imageUrl)
        }

        companion object {
            private const val MATCH_ID = "matchId"
            private const val NAME = "matchName"
            private const val IMAGE_URL = "matchImageUrl"

            /** Null when no chat should be opened. */
            fun from(intent: Intent): Chat? =
                    Chat(intent.getStringExtra(MATCH_ID) ?: return null, intent.getStringExtra(NAME).orEmpty(), intent.getStringExtra(IMAGE_URL))
        }
    }

    @Serializable
    data object Map : Route
}
