package com.pinder.app.profile

import com.pinder.app.MainDispatcherExtension
import com.pinder.app.MainDispatcherExtension.Companion.show
import com.pinder.app.anything
import com.pinder.app.common.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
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
    private val repository = mock(ProfileRepository::class.java)
    private lateinit var viewModel: ProfileViewModel

    @BeforeEach
    fun setup() {
        whenever(repository.name).thenReturn(name)
        whenever(repository.description).thenReturn(description)
        whenever(repository.images).thenReturn(images)
        doAnswer {
            name.value = Resource.success(it.getArgument(0))
            description.value = Resource.success(it.getArgument(1))
            null
        }.`when`(repository).saveUserInformation(anything(), anything())
        viewModel = ProfileViewModel(repository)
        show(viewModel.text)
        show(viewModel.photos)
    }

    @Test
    fun beforeProfileIsLoaded_nothingIsShownOrSaved() {
        viewModel.editName("Ania")
        viewModel.saveText()

        assertNull(viewModel.text.value)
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
        assertEquals(ProfileText("Ania", ""), viewModel.text.value)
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
        assertEquals(ProfileText("Anna", ""), viewModel.text.value)
    }

    @Test
    fun emptyName_isNotSaved_andTheOldOneComesBack() {
        load("Ania", "Bio")
        viewModel.editName(" ")
        assertEquals(" ", viewModel.text.value!!.name)
        viewModel.editDescription("New bio")
        viewModel.saveText()

        verify(repository).saveUserInformation("Ania", "New bio")
        assertEquals(ProfileText("Ania", "New bio"), viewModel.text.value)
    }

    @Test
    fun profileLoadedAgain_doesNotReplaceUnsavedText() {
        load("Ania", "Bio")
        viewModel.editDescription("New bio")
        load("Ania", "Bio")
        assertEquals("New bio", viewModel.text.value!!.description)
    }

    @Test
    fun afterSaving_changesFromAnotherPhoneAreShown() {
        load("Ania", "Bio")
        viewModel.editDescription("New bio")
        viewModel.saveText()
        load("Ania", "From another phone")
        assertEquals("From another phone", viewModel.text.value!!.description)
    }

    @Test
    fun tooLongTexts_areCut() {
        load("Ania", "Bio")
        viewModel.editName("A name longer than allowed")
        assertEquals("A name longer t", viewModel.text.value!!.name)
        viewModel.editDescription("1\n2\n3\n4\n5")
        viewModel.editDescription("1\n2\n3\n4\n5\n")
        assertEquals("1\n2\n3\n4\n5", viewModel.text.value!!.description)
        viewModel.editDescription("a".repeat(201))
        assertEquals(200, viewModel.text.value!!.description.length)
    }

    @Test
    fun photos_areChosenByTheirPosition() {
        images.value = Resource.success(arrayListOf("a", "b", "c"))
        assertEquals(listOf("a", "b", "c"), viewModel.photos.value)

        viewModel.deletePhoto(2)
        viewModel.makePhotoMain(1)
        val order = inOrder(repository)
        order.verify(repository).setImagePosition(2)
        order.verify(repository).deleteImage()
        order.verify(repository).setImagePosition(1)
        order.verify(repository).setDefault()
    }

    private fun load(name: String, description: String) {
        this.name.value = Resource.success(name)
        this.description.value = Resource.success(description)
    }

    private fun assertNothingSaved() {
        verify(repository, never()).saveUserInformation(anything(), anything())
    }
}
