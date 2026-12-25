package com.pinder.app

import android.app.Activity
import android.os.Build
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.pinder.app.common.SharedPreferencesHelper
import com.pinder.app.location.LocationPermission
import com.pinder.app.main.MainActivity
import com.pinder.app.settings.LooksViewModel
import com.pinder.app.tags.PREFERENCES_TAG
import com.pinder.app.ui.look.Look
import java.util.Calendar
import java.util.UUID
import java.util.concurrent.TimeUnit
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.runner.RunWith

/**
 * The whole app with the local Firebase, tapped the way a user does it. Every test has its own user
 * and people, who can only be found by their unusual age.
 */
@RunWith(AndroidJUnit4::class)
abstract class DeviceTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val run = UUID.randomUUID().toString().take(8)
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val auth get() = FirebaseAuth.getInstance()
    private var isLocal = false

    /** Some looks change titles to capital letters, so tests use the first one. The chosen one belongs to the phone. */
    private val savedLook = SharedPreferencesHelper.getLook(instrumentation.targetContext)
    protected val myId = "${LocalFirebase.PREFIX}me-$run"
    protected val myEmail = "$myId@example.com"
    protected val password = "local-only"

    @Before
    fun prepare() {
        LocalFirebase.check()
        isLocal = true
        LocalFirebase.removeTestData()
        auth.signOut()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            instrumentation.uiAutomation.grantRuntimePermission(instrumentation.targetContext.packageName, LocationPermission.PERMISSION)
        }
        LocalFirebase.createAccount(myId, myEmail, password)
        LocalFirebase.update(user(myId, "Ola", "Female", "Always late for the bus", emptyMap()))
    }

    /** Screens are closed first, because they still use the account. */
    @After
    fun cleanUp() {
        // Nobody is signed out of a real project
        if (!isLocal) return
        openActivities().forEach { activity ->
            instrumentation.runOnMainSync {
                (activity as? MainActivity)?.show(Look.named(savedLook))
                activity.finishAndRemoveTask()
            }
        }
        waitUntil("the app is closed") { openActivities().isEmpty() }
        auth.signOut()
        LocalFirebase.removeTestData()
    }

    private fun MainActivity.show(look: Look) = ViewModelProvider(this)[LooksViewModel::class.java].choose(look)

    protected fun launch(): ActivityScenario<MainActivity> = ActivityScenario.launch(MainActivity::class.java).onActivity { it.show(Look.DEFAULT) }

    // ---------- People

    /** @return the id */
    protected fun addPerson(name: String, likesMe: Boolean = false, sex: String = "Male", tags: List<String> = emptyList()): String {
        val id = "${LocalFirebase.PREFIX}${name.lowercase()}-$run"
        LocalFirebase.update(user(id, name, sex, "$name likes long walks", tags.associateWith { "Any" }))
        if (likesMe) LocalFirebase.update(mapOf("Users/$myId/connections/yes/$id" to true))
        return id
    }

    /** @param messages true when I wrote it */
    protected fun addMatch(name: String, tags: List<String> = emptyList(), vararg messages: Pair<Boolean, String>): String {
        val id = addPerson(name, tags = tags)
        val chat = chatWith(id)
        val match = mapOf("ChatId" to chat, "mutualTags" to tags.associateWith { true })
        LocalFirebase.update(mapOf(
                "Users/$myId/connections/yes/$id" to true, "Users/$id/connections/yes/$myId" to true,
                "Users/$myId/connections/matches/$id" to match, "Users/$id/connections/matches/$myId" to match,
                "ChatMembers/$chat" to mapOf(myId to true, id to true)))
        messages.forEachIndexed { index, (isMine, text) -> addMessage(id, "m$index", isMine, text) }
        return id
    }

    protected fun addMessage(matchId: String, key: String, isMine: Boolean, text: String) =
            LocalFirebase.update(mapOf("Chat/${chatWith(matchId)}/$key" to mapOf("createdByUser" to (if (isMine) myId else matchId), "text" to text)))

    protected fun chatWith(matchId: String) = "$matchId-chat"

    private fun user(id: String, name: String, sex: String, description: String, tags: Map<String, String>): Map<String, Any?> = mapOf(
            "Users/$id" to mapOf(
                    "name" to name, "sex" to sex, "dateOfBirth" to BIRTH_DATE, "description" to description,
                    "profileImageUrl" to "default", "showMyLocation" to true, "sortByDistance" to false,
                    "location" to mapOf("latitude" to 52.23, "longitude" to 21.01, "locality" to "Test City", "countryName" to "Test Country"),
                    "tags" to (tags + (PREFERENCES_TAG to "Any")).mapValues { (_, gender) -> mapOf("gender" to gender, "minAge" to "$AGE", "maxAge" to "$AGE", "maxDistance" to "100000") }),
            "Geofire/$id" to mapOf("g" to "u3qcnhheum", "l" to listOf(52.23, 21.01))) + (tags.keys + PREFERENCES_TAG).map { "Tags/$it/$id" to true }

    // ---------- The app

    /** Opens the main screen as somebody who has signed in before. */
    protected fun openApp(): ActivityScenario<MainActivity> {
        Tasks.await(auth.signInWithEmailAndPassword(myEmail, password), WAIT, TimeUnit.MILLISECONDS)
        val app = launch()
        see(hasText("Discover") and isSelectable())
        return app
    }

    protected fun openTab(name: String) = tap(hasText(name) and isSelectable())

    protected fun see(text: String) = see(hasText(text))

    /** Waits, because data comes from the server. */
    protected fun see(what: SemanticsMatcher): SemanticsNodeInteraction {
        waitUntil("visible: ${what.description}") { count(what) > 0 }
        return compose.onNode(what)
    }

    protected fun doNotSee(text: String) = doNotSee(hasText(text))

    protected fun doNotSee(what: SemanticsMatcher) = waitUntil("not visible: ${what.description}") { count(what) == 0 }

    protected fun tap(text: String) = tap(hasText(text))

    protected fun tapIcon(description: String) = tap(hasContentDescription(description))

    protected fun tap(what: SemanticsMatcher) {
        see(what).performClick()
    }

    /** The same word can also be on the screen under the window. */
    protected fun tapInDialog(text: String) = tap(hasText(text) and hasAnyAncestor(isDialog()))

    protected fun write(field: String, text: String) {
        see(hasText(field) and hasSetTextAction()).performTextInput(text)
    }

    protected fun waitForData(path: String, expected: Any?) {
        var found: Any? = null
        try {
            waitUntil(path) {
                found = LocalFirebase.read(path)
                found?.toString() == expected?.toString()
            }
        } catch (e: AssertionError) {
            throw AssertionError("$path should be $expected, but is $found", e)
        }
    }

    protected fun waitUntil(what: String, condition: () -> Boolean) = try {
        compose.waitUntil(WAIT, condition)
    } catch (e: Throwable) {
        throw AssertionError("Not true after ${WAIT / 1000} s: $what. On the screen: ${textsOnScreen()}", e)
    }

    private fun count(what: SemanticsMatcher) = compose.onAllNodes(what).fetchSemanticsNodes(atLeastOneRootRequired = false).size

    private fun textsOnScreen() = try {
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text)).fetchSemanticsNodes(atLeastOneRootRequired = false)
                .flatMap { it.config[SemanticsProperties.Text] }.map { it.text.take(60) }
    } catch (e: Throwable) {
        "unknown, $e"
    }

    private fun openActivities(): List<Activity> {
        var open = emptyList<Activity>()
        instrumentation.runOnMainSync {
            open = Stage.entries.filterNot { it == Stage.DESTROYED }.flatMap { ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(it) }
        }
        return open
    }

    protected companion object {
        /** Nobody else in the local Firebase is so old. */
        const val AGE = 97
        val BIRTH_DATE = "01/01/${Calendar.getInstance().get(Calendar.YEAR) - AGE}"
        const val WAIT = 15_000L
    }
}
