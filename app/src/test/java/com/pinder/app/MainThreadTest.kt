package com.pinder.app

import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.common.Event
import com.pinder.app.common.Resource
import com.pinder.app.common.collectWhenStarted
import com.pinder.app.profile.PhotoActions
import com.pinder.app.profile.ProfileRepository
import com.pinder.app.profile.ProfileScreen
import com.pinder.app.profile.ProfileViewModel
import com.pinder.app.tags.PopularTagsObject
import com.pinder.app.tags.PopularTagsRepository
import com.pinder.app.tags.PopularTagsViewModel
import com.pinder.app.ui.PinderTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** Things that depend on the order of work on the real main thread, which the other tests of view models replace. */
@RunWith(RobolectricTestRunner::class)
class MainThreadTest {
    @get:Rule
    val compose = createComposeRule()

    private fun profile(): ProfileViewModel {
        val repository = mock(ProfileRepository::class.java)
        `when`(repository.name).thenReturn(MutableStateFlow(Resource.success("Ania")))
        `when`(repository.description).thenReturn(MutableStateFlow(Resource.success("Bio")))
        `when`(repository.images).thenReturn(MutableStateFlow(null))
        return ProfileViewModel(repository)
    }

    @Test
    fun editedText_changesAtOnce() {
        val viewModel = profile()
        viewModel.editName("Ann")
        assertEquals("Ann", viewModel.text.value?.name)
        viewModel.editName("Anna")
        assertEquals("Anna", viewModel.text.value?.name)
    }

    @Test
    fun typedLetters_reachTheScreen() {
        val viewModel = profile()
        compose.setContent {
            val text by viewModel.text.collectAsStateWithLifecycle()
            PinderTheme { ProfileScreen(text, emptyList(), false, PhotoActions({}, {}, {}), viewModel::editName, viewModel::editDescription) }
        }
        compose.onNodeWithText("Bio").performTextInput("1")
        compose.onNodeWithText("1Bio").performTextInput("2")
        compose.waitForIdle()
        compose.onNodeWithText("12Bio").assertIsDisplayed()
    }

    @Test
    fun popularTags_areSortedOnceForAWholeGroup() {
        val found = MutableStateFlow<Resource<List<PopularTagsObject>>?>(null)
        val repository = mock(PopularTagsRepository::class.java)
        `when`(repository.allPopularTags).thenReturn(found)
        val shown = ArrayList<List<PopularTagsObject>?>()
        val screen = CoroutineScope(Dispatchers.Main.immediate)
        screen.launch { PopularTagsViewModel(repository).tags.collect { shown += it } }
        shadowOf(Looper.getMainLooper()).idle()

        val tags = ArrayList<PopularTagsObject>()
        for (people in 1..100) {
            tags += PopularTagsObject("tag$people", people)
            found.value = Resource.success(tags)
        }
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(listOf(null, tags.reversed()), shown)
        screen.cancel()
    }

    @Test
    fun events_waitUntilTheScreenIsVisible_andComeOnce() {
        val owner = object : LifecycleOwner {
            override val lifecycle = LifecycleRegistry(this)
        }
        val events = MutableStateFlow<Event<String>?>(null)
        val handled = ArrayList<String>()
        owner.lifecycle.currentState = Lifecycle.State.CREATED
        events.collectWhenStarted(owner) { event -> event?.getContentIfNotHandled()?.let { handled += it } }
        events.value = Event("signed in")
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(emptyList<String>(), handled)

        repeat(2) {
            owner.lifecycle.currentState = Lifecycle.State.RESUMED
            shadowOf(Looper.getMainLooper()).idle()
            owner.lifecycle.currentState = Lifecycle.State.CREATED
        }
        assertEquals(listOf("signed in"), handled)
    }
}
