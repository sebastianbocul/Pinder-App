package com.pinder.app.viewmodels

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pinder.app.models.ProfileMessage
import com.pinder.app.repository.ProfileRepository
import com.pinder.app.util.Event
import com.pinder.app.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** What other people read about me. */
data class ProfileText(val name: String, val description: String)

class ProfileViewModel(private val profileRepository: ProfileRepository) : ViewModel() {
    private val _text = MutableStateFlow<ProfileText?>(null)

    /** Whether the text in the fields differs from the saved one. */
    private var isEdited = false
    private val saved get() = toText(profileRepository.name.value, profileRepository.description.value)

    /** Null until the profile is loaded. Changes at once when edited, because text fields show it while typing. */
    val text: StateFlow<ProfileText?> get() = _text

    init {
        viewModelScope.launch {
            combine(profileRepository.name, profileRepository.description, ::toText).collect { if (!isEdited) _text.value = it }
        }
    }

    private fun toText(name: Resource<String>?, description: Resource<String>?) =
            name?.data?.let { ProfileText(it, description?.data.orEmpty()) }

    /** Addresses of my photos, from the main one. Null until they are loaded. */
    val photos: StateFlow<List<String>?> = profileRepository.images
            .map { it?.run { data.orEmpty().toList() } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), null)
    val message: StateFlow<Event<ProfileMessage>?> get() = profileRepository.message
    val isPhotoSent: StateFlow<Boolean> get() = profileRepository.showProgressBar

    fun editName(name: String) = edit { it.copy(name = name.take(MAX_NAME_LENGTH)) }

    /** Ignores lines above the limit, so that they do not cover the whole screen of other people. */
    fun editDescription(description: String) {
        if (description.lines().size <= MAX_LINES) edit { it.copy(description = description.take(MAX_DESCRIPTION_LENGTH)) }
    }

    private fun edit(change: (ProfileText) -> ProfileText) {
        val text = change(_text.value ?: return)
        isEdited = text != saved
        _text.value = text
    }

    /**
     * Saves the edited text. Before the profile is loaded there is nothing to compare with,
     * and saving would replace it with empty fields.
     */
    fun saveText() {
        val saved = saved ?: return
        val text = _text.value ?: return
        if (!isEdited) return
        // Other people have to see some name
        val correct = ProfileText(text.name.trim().ifEmpty { saved.name }, text.description.trim())
        if (correct != saved) profileRepository.saveUserInformation(correct.name, correct.description)
        // From now on changes from another phone are shown
        isEdited = false
        _text.value = correct
    }

    fun loadPhotos() = profileRepository.loadImages()

    fun addPhoto(picture: Uri) = profileRepository.addImage(picture)

    fun deletePhoto(position: Int) {
        profileRepository.setImagePosition(position)
        profileRepository.deleteImage()
    }

    fun makePhotoMain(position: Int) {
        profileRepository.setImagePosition(position)
        profileRepository.setDefault()
    }

    companion object {
        const val MAX_NAME_LENGTH = 15
        const val MAX_DESCRIPTION_LENGTH = 200
        const val MAX_LINES = 5
    }
}
