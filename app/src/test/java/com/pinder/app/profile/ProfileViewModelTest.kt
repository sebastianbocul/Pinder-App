package com.pinder.app.profile

import android.net.Uri
import com.pinder.app.MainDispatcherExtension
import com.pinder.app.MainDispatcherExtension.Companion.show
import com.pinder.app.anything
import com.pinder.app.common.Event
import com.pinder.app.common.Resource
import com.pinder.app.settings.SettingsRepository
import java.util.Calendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mockito.doAnswer
import org.mockito.Mockito.inOrder
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when` as whenever

@ExtendWith(MainDispatcherExtension::class)
class ProfileViewModelTest {
    private val name = MutableStateFlow<Resource<String>?>(null)
    private val description = MutableStateFlow<Resource<String>?>(null)
    private val images = MutableStateFlow<Resource<ArrayList<String>>?>(null)
    private val isSending = MutableStateFlow(false)
    private val messages = MutableStateFlow<Event<ProfileMessage>?>(null)
    private val repository = mock(ProfileRepository::class.java)
    private lateinit var viewModel: ProfileViewModel

    @BeforeEach
    fun setup() {
        whenever(repository.name).thenReturn(name)
        whenever(repository.description).thenReturn(description)
        whenever(repository.images).thenReturn(images)
        whenever(repository.showProgressBar).thenReturn(isSending)
        whenever(repository.message).thenReturn(messages)
        doAnswer {
            name.value = Resource.success(it.getArgument(0))
            description.value = Resource.success(it.getArgument(1))
            null
        }.`when`(repository).saveUserInformation(anything(), anything())
        viewModel = ProfileViewModel(repository)
    }

    @Test
    fun beforeProfileIsLoaded_nothingIsShownOrSaved() {
        viewModel.editName("Ania")
        viewModel.saveText()

        assertNull(viewModel.uiState.value.text)
        assertNothingSaved()
    }

    @Test
    fun unchangedProfile_isNotSaved() {
        load("Ania", "Bio")
        viewModel.saveText()
        viewModel.editDescription("Bio!")
        viewModel.editDescription("Bio")
        viewModel.saveText()

        assertNothingSaved()
    }

    @Test
    fun profileWithoutDescription_canGetOne() {
        name.value = Resource.success("Ania")
        assertEquals(ProfileText("Ania", ""), viewModel.uiState.value.text)
        viewModel.editDescription("Bio")
        viewModel.saveText()
        verify(repository).saveUserInformation("Ania", "Bio")
    }

    @Test
    fun changedText_isSavedOnce_andWithoutSpacesAround() {
        load("Ania", "Bio")
        viewModel.editName("Anna ")
        viewModel.editDescription("")
        viewModel.saveText()
        viewModel.saveText()

        verify(repository).saveUserInformation("Anna", "")
        assertEquals(ProfileText("Anna", ""), viewModel.uiState.value.text)
    }

    @Test
    fun emptyName_isNotSaved_andTheOldOneComesBack() {
        load("Ania", "Bio")
        viewModel.editName(" ")
        assertEquals(" ", viewModel.uiState.value.text!!.name)
        viewModel.editDescription("New bio")
        viewModel.saveText()

        verify(repository).saveUserInformation("Ania", "New bio")
        assertEquals(ProfileText("Ania", "New bio"), viewModel.uiState.value.text)
    }

    @Test
    fun profileLoadedAgain_doesNotReplaceUnsavedText() {
        load("Ania", "Bio")
        viewModel.editDescription("New bio")
        load("Ania", "Bio")
        assertEquals("New bio", viewModel.uiState.value.text!!.description)
    }

    @Test
    fun afterSaving_changesFromAnotherPhoneAreShown() {
        load("Ania", "Bio")
        viewModel.editDescription("New bio")
        viewModel.saveText()
        load("Ania", "From another phone")
        assertEquals("From another phone", viewModel.uiState.value.text!!.description)
    }

    @Test
    fun tooLongTexts_areCut() {
        load("Ania", "Bio")
        viewModel.editName("A name longer than allowed")
        assertEquals("A name longer t", viewModel.uiState.value.text!!.name)
        viewModel.editDescription("1\n2\n3\n4\n5")
        viewModel.editDescription("1\n2\n3\n4\n5\n")
        assertEquals("1\n2\n3\n4\n5", viewModel.uiState.value.text!!.description)
        viewModel.editDescription("a".repeat(201))
        assertEquals(200, viewModel.uiState.value.text!!.description.length)
    }

    @Test
    fun photos_areChosenByTheirPosition() {
        images.value = Resource.success(arrayListOf("a", "b", "c"))
        assertEquals(listOf("a", "b", "c"), viewModel.uiState.value.photos)

        viewModel.deletePhoto(2)
        viewModel.movePhoto(1, 0)
        val order = inOrder(repository)
        order.verify(repository).setImagePosition(2)
        order.verify(repository).deleteImage()
        order.verify(repository).moveImage(1, 0)
    }

    @Test
    fun seventhPhoto_isNotSent() {
        val picture = mock(Uri::class.java)
        images.value = Resource.success(ArrayList((1..6).map { "$it" }))
        viewModel.addPhoto(picture)
        runBlocking { verify(repository, never()).addImage(anything()) }
        images.value = Resource.success(ArrayList((1..5).map { "$it" }))
        viewModel.addPhoto(picture)
        runBlocking { verify(repository).addImage(picture) }
    }

    @Test
    fun sendingAPhoto_isShown_andItsResultOnlyOnce() {
        isSending.value = true
        assertTrue(viewModel.uiState.value.isPhotoSent)
        isSending.value = false
        assertFalse(viewModel.uiState.value.isPhotoSent)
        messages.value = Event(ProfileMessage.IMAGE_ADDED)
        assertEquals(ProfileMessage.IMAGE_ADDED, viewModel.uiState.value.message)
        viewModel.messageShown()
        assertNull(viewModel.uiState.value.message)
        // Another phone screen with the same repository
        assertNull(ProfileViewModel(repository).uiState.value.message)
    }

    @Test
    fun myOwnTab_showsWhoIAm() {
        val settings = mock(SettingsRepository::class.java)
        val birthDate = MutableStateFlow<Resource<String>?>(null)
        whenever(settings.date).thenReturn(birthDate)
        val me = MeViewModel(repository, settings).uiState.also { show(it) }
        assertEquals(MeUiState(), me.value)
        load("Ania", "Bio")
        images.value = Resource.success(arrayListOf("a", "b"))
        birthDate.value = Resource.success("not a date")
        assertEquals(MeUiState("Ania", null, listOf("a", "b")), me.value)
        birthDate.value = Resource.success("01/01/${Calendar.getInstance().get(Calendar.YEAR) - 30}")
        assertEquals(30, me.value.age)
    }

    private fun load(name: String, description: String) {
        this.name.value = Resource.success(name)
        this.description.value = Resource.success(description)
    }

    private fun assertNothingSaved() {
        verify(repository, never()).saveUserInformation(anything(), anything())
    }
}
