package com.pinder.app.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.pinder.app.cards.Answer
import com.pinder.app.chat.ChatRoute
import com.pinder.app.location.LocationPermission
import com.pinder.app.login.LocationPermissionRoute
import com.pinder.app.login.LoginRoute
import com.pinder.app.login.RegistrationRoute
// import com.pinder.app.map.MapRoute
import com.pinder.app.profile.FirstPhotoRoute
import com.pinder.app.profile.ProfileRoute
import com.pinder.app.settings.BlockedRoute
import com.pinder.app.settings.LooksRoute
import com.pinder.app.settings.SettingsRoute
import com.pinder.app.userprofile.UserProfileRoute

/**
 * All screens and the ways between them.
 *
 * @param chatToOpen the chat from a tapped notification
 * @param onSignedOut the whole app should start again
 */
@Composable
fun PinderApp(chatToOpen: Route.Chat?, onChatOpened: () -> Unit, onSignedOut: () -> Unit) {
    val context = LocalContext.current
    val opened = rememberNavBackStack(Route.Login)
    // An answer given in the profile, for which the card still has to fly away
    var answerFromProfile by remember { mutableStateOf<Answer?>(null) }

    fun back() {
        if (opened.size > 1) opened.removeAt(opened.lastIndex)
    }

    /** Without a way back. */
    fun startWith(route: Route) {
        opened.add(route)
        while (opened.size > 1) opened.removeAt(0)
    }

    fun openMain() = startWith(Route.Main(if (chatToOpen == null) Tab.CARDS else Tab.MATCHES))

    /** What a signed-in user sees first. */
    fun openApp() = if (LocationPermission.isGranted(context)) openMain() else startWith(Route.LocationPermission)

    val isMainOpen = opened.firstOrNull() is Route.Main
    LaunchedEffect(chatToOpen, isMainOpen) {
        if (chatToOpen == null || !isMainOpen) return@LaunchedEffect
        opened.closeAll<Route.Chat>()
        opened.add(chatToOpen)
        onChatOpened()
    }

    NavDisplay(
            backStack = opened,
            onBack = ::back,
            // Each opened screen has its own saved state and view models, until it is closed
            entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator(), rememberViewModelStoreNavEntryDecorator()),
            entryProvider = entryProvider {
                entry<Route.Login> {
                    LoginRoute(onSignedIn = ::openApp, onRegister = { withEmail -> opened.add(Route.Registration(withEmail)) })
                }
                entry<Route.Registration> { RegistrationRoute(it.withEmail, onRegistered = { startWith(Route.FirstPhoto) }, onBack = ::back) }
                entry<Route.FirstPhoto> { FirstPhotoRoute(onDone = ::openApp) }
                entry<Route.LocationPermission> { LocationPermissionRoute(onAllowed = ::openMain) }
                entry<Route.Main> {
                    MainRoute(it.firstTab, answerFromProfile, onAnswerUsed = { answerFromProfile = null }, onOpen = opened::add)
                }
                entry<Route.EditProfile> { ProfileRoute(onBack = ::back) }
                entry<Route.Settings> { SettingsRoute(onSignedOut, onOpenLooks = { opened.add(Route.Looks) }, onOpenBlocked = { opened.add(Route.Blocked) }, onBack = ::back) }
                entry<Route.Blocked> { BlockedRoute(onBack = ::back) }
                entry<Route.Looks> { LooksRoute(onBack = ::back) }
                entry<Route.Profile> { route ->
                    UserProfileRoute(route,
                            onBack = ::back,
                            onAnswer = {
                                answerFromProfile = Answer(route.userId, it)
                                back()
                            },
                            // Also closes the chat or the map from which it was opened
                            onUnmatched = { while (opened.size > 1) back() },
                            onBlocked = {
                                if (route.isOnCard) answerFromProfile = Answer(route.userId, isLiked = false, isBlocked = true)
                                while (opened.size > 1) back()
                            })
                }
                entry<Route.Chat> { ChatRoute(it, onOpenProfile = { opened.add(Route.Profile(it.matchId, isOnCard = false)) }, onBack = ::back) }
                // The map is switched off
                // entry<Route.Map> { MapRoute(onOpen = opened::add, onBack = ::back) }
            })
}

private inline fun <reified T : Route> MutableList<NavKey>.closeAll() = removeAll { it is T }
