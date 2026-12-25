package com.pinder.app

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.pinder.app.cards.Card
import com.pinder.app.cards.CardsScreen
import com.pinder.app.cards.CardsUiState
import com.pinder.app.cards.NewMatchScreen
import com.pinder.app.chat.ChatObject
import com.pinder.app.chat.ChatScreen
import com.pinder.app.common.Resource.Status
import com.pinder.app.login.LocationPermissionScreen
import com.pinder.app.login.LoginActions
import com.pinder.app.login.LoginScreen
import com.pinder.app.login.RegistrationScreen
import com.pinder.app.login.SplashScreen
import com.pinder.app.main.MainScreen
import com.pinder.app.main.SHOWN_AFTER
import com.pinder.app.main.Tab
import com.pinder.app.main.WithOfflineMessage
import com.pinder.app.matches.MatchesObject
import com.pinder.app.matches.MatchesScreen
import com.pinder.app.matches.MatchesUiState
import com.pinder.app.notifications.NotificationsQuestion
import com.pinder.app.profile.FirstPhotoScreen
import com.pinder.app.profile.MeScreen
import com.pinder.app.profile.MeUiState
import com.pinder.app.profile.PhotoActions
import com.pinder.app.profile.ProfileScreen
import com.pinder.app.profile.ProfileText
import com.pinder.app.settings.AccountSettings
import com.pinder.app.settings.BlockedPerson
import com.pinder.app.settings.BlockedScreen
import com.pinder.app.settings.BlockedUiState
import com.pinder.app.settings.LooksScreen
import com.pinder.app.settings.SettingsActions
import com.pinder.app.settings.SettingsScreen
import com.pinder.app.settings.SettingsUiState
import com.pinder.app.tags.Preferences
import com.pinder.app.tags.PreferencesDialog
import com.pinder.app.ui.PinderTheme
import com.pinder.app.ui.look.Look
import com.pinder.app.userprofile.Relation
import com.pinder.app.userprofile.UserProfile
import com.pinder.app.userprofile.UserProfileActions
import com.pinder.app.userprofile.UserProfileScreen
import java.io.File
import java.util.Calendar
import org.junit.Assume.assumeNotNull
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Saves pictures of all screens in all looks, with invented people. It is not a test, so it is skipped
 * unless it is asked for; `config/look-pictures.sh` does it.
 *
 * Arguments: `people`: a folder with photos called name0.jpg, name1.jpg, name2.jpg; `looks`, `screens` and `themes`
 * (light, dark): names after commas, all when missing.
 */
@RunWith(AndroidJUnit4::class)
class LookPictures {
    private val arguments = InstrumentationRegistry.getArguments()
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private var folder = ""
    private var shown by mutableStateOf<Triple<Look, Boolean, @Composable () -> Unit>?>(null)

    private fun photo(name: String, number: Int = 0) = "file://$folder/$name$number.jpg"

    private fun chosen(argument: String) = arguments.getString(argument)?.split(",")

    private fun card(name: String, birthDate: String, distance: Double, description: String, likesMe: Boolean = false) =
            Card(name, name.replaceFirstChar(Char::uppercase), photo(name), (0..2).map { photo(name, it) }, "Male", birthDate, "", emptyMap(), distance, "", likesMe, description)

    private val people
        get() = listOf(card("tomek", "12/04/1998", 3.0, "Climbs in the morning, bakes in the evening. Looking for someone to share both.", likesMe = true),
                card("adam", "02/09/1995", 4.0, "Old books, long walks."), card("marek", "11/06/1994", 5.0, ""), card("ola", "21/03/1997", 7.0, ""),
                card("kuba", "30/01/1999", 6.0, ""))

    private fun matches(): MatchesUiState {
        fun match(name: String, message: String?, isMine: Boolean) = MatchesObject(name, name.replaceFirstChar(Char::uppercase), photo(name), message, isMine, message != null && !isMine, "1", emptyList())
        return MatchesUiState(emptyList(), null, listOf(match("zosia", null, false), match("marek", null, false), match("iga", null, false),
                match("tomek", "Saturday at 8, by the fountain?", false), match("ola", "I will bring the blanket", true),
                match("adam", "That film was so good!", false), match("kuba", "Good night :)", true), match("ania", "See you on Sunday", false)))
    }

    private fun chat(): List<ChatObject> {
        val noon = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 12); set(Calendar.MINUTE, 5) }.timeInMillis
        fun message(text: String, isMine: Boolean) = ChatObject(text, isMine, if (isMine) photo("ania") else photo("tomek"), text, noon.takeIf { text.startsWith("Hi Ania") })
        return listOf(message("Hi Ania! Is it you on the climbing wall?", false), message("It is! I was so scared up there", true), message("But the view was worth it", true),
                message("Then I know a hill you will like", false), message("Only if there is something to eat after", true),
                message("I bake. Lemon cake?", false), message("You had me at lemon", true), message("Saturday at 8, by the fountain?", false))
    }

    private val screens: Map<String, @Composable (Look) -> Unit> = linkedMapOf(
            "01-discover" to { _ -> Main(Tab.CARDS) { Cards(CardsUiState(Status.SUCCESS, people, Preferences(), disliked = people.last())) } },
            "02-matches" to { _ -> Main(Tab.MATCHES) { MatchesScreen(matches(), {}) } },
            "03-chat" to { _ -> ChatScreen("Tomek", photo("tomek"), Status.SUCCESS, chat(), {}, {}, {}) },
            "04-new-match" to { _ -> Main(Tab.CARDS) { Cards(CardsUiState(Status.SUCCESS, people.drop(1), Preferences())) }; NewMatchScreen(people[0], photo("ania"), {}, {}) },
            "05-person" to { _ ->
                UserProfileScreen(UserProfile("Tomek", "Male", "12/04/1998", "Gdańsk", people[0].description, 3.0, emptyList(), people[0].images), Relation.CARD, UserProfileActions())
            },
            "06-profile" to { _ -> Main(Tab.PROFILE) { MeScreen(MeUiState("Ania", 27, listOf(photo("ania"), photo("ania", 1))), {}, {}) } },
            "07-edit-profile" to { _ ->
                ProfileScreen(ProfileText("Ania", "Afraid of heights, climbs anyway."), listOf(photo("ania"), photo("ania", 1), photo("ania", 2)), false, PhotoActions({}, {}, { _, _ -> }), {}, {}, {})
            },
            "08-settings" to { look -> SettingsScreen(SettingsUiState(AccountSettings("14/05/1999", true, true), look), "1.7", false, SettingsActions(), {}) },
            "09-looks" to { look -> LooksScreen(look, {}, {}) },
            "10-preferences" to { _ -> Main(Tab.CARDS) { Cards(CardsUiState(Status.SUCCESS, people, Preferences(), disliked = people.last())) }; PreferencesDialog(Preferences("Male", 25, 35, 50), {}, {}) },
            "11-nobody-new" to { _ -> Main(Tab.CARDS) { Cards(CardsUiState(Status.SUCCESS, emptyList(), Preferences())) } },
            "12-login" to { _ -> LoginScreen(null, false, null, LoginActions()) },
            "13-registration" to { _ -> RegistrationScreen(true, "Ania", false, null, { _, _ -> }, {}) },
            "14-location" to { _ -> LocationPermissionScreen(false, {}, {}) },
            "15-start" to { _ -> SplashScreen() },
            "16-notifications" to { _ -> Main(Tab.MATCHES) { MatchesScreen(matches(), {}, question = { NotificationsQuestion({}, {}, it) }) } },
            "17-blocked" to { _ -> BlockedScreen(BlockedUiState(listOf("adam", "kuba", "marek").map { BlockedPerson(it, it.replaceFirstChar(Char::uppercase), photo(it)) }), {}, {}, {}) },
            "18-offline" to { _ -> WithOfflineMessage(isOnline = false) { Main(Tab.MATCHES) { MatchesScreen(matches(), {}) } } },
            "19-first-photo" to { _ -> FirstPhotoScreen(photo("ania"), false, {}, {}) },
            "20-first-photo-empty" to { _ -> FirstPhotoScreen(null, false, {}, {}) })

    @Composable
    private fun Main(tab: Tab, content: @Composable () -> Unit) = MainScreen(tab, {}, unreadConversations = matches().matches.count { it.isUnread }) { content() }

    @Composable
    private fun Cards(state: CardsUiState) = CardsScreen(state, null, { _, _ -> }, {}, {}, {})

    @Test
    fun savePictures() {
        val everybody = arguments.getString("people")
        assumeNotNull(everybody)
        val pictures = File(instrumentation.targetContext.externalCacheDir, "looks").apply { mkdirs() }
        ActivityScenario.launch(ComponentActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.setContent {
                    // Everything from the beginning, so that nothing is scrolled
                    shown?.let { (look, isDark, content) -> key(content) { PinderTheme(look, isDark, content) } }
                }
            }
            for (look in Look.entries.filter { chosen("looks")?.contains(it.name) != false }) for (isDark in listOf(false, true)) {
                val theme = if (isDark) "dark" else "light"
                if (chosen("themes")?.contains(theme) == false) continue
                folder = "$everybody/${if (look.isAnime) "anime" else "flat"}"
                scenario.onActivity { it.enableEdgeToEdge(if (isDark) SystemBarStyle.dark(0) else SystemBarStyle.light(0, 0)) }
                for ((name, screen) in screens) if (chosen("screens")?.contains(name.take(2)) != false) {
                    scenario.onActivity { shown = Triple(look, isDark) { screen(look) } }
                    instrumentation.waitForIdleSync()
                    SystemClock.sleep(when (name) {
                        "09-looks" -> 1500
                        "18-offline" -> SHOWN_AFTER + 1000
                        else -> 650
                    })
                    File(pictures, "${look.name.lowercase()}-$theme-$name.jpg").outputStream().use { instrumentation.uiAutomation.takeScreenshot().compress(Bitmap.CompressFormat.JPEG, 90, it) }
                }
            }
        }
    }
}
