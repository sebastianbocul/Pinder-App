package com.pinder.app.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pinder.app.common.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What other people read about me. */
data class ProfileText(val name: String, val description: String)

/**
 * @param text null until it is loaded
 * @param photos addresses of my photos, from the main one; null until they are loaded
 * @param message what happened to a photo, until [ProfileViewModel.messageShown]
 */
data class ProfileUiState(
        val text: ProfileText? = null,
        val photos: List<String>? = null,
        val isPhotoSent: Boolean = false,
        val message: ProfileMessage? = null)

@HiltViewModel
class ProfileViewModel @Inject constructor(private val profileRepository: ProfileRepository) : ViewModel() {
    /** Changes at once when the text is edited, because text fields show it while typing. */
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    /** Whether the text in the fields differs from the saved one. */
    private var isEdited = false
    private val saved get() = toText(profileRepository.name.value, profileRepository.description.value)

    init {
        profileRepository.loadImages()
        viewModelScope.launch {
            combine(profileRepository.name, profileRepository.description, ::toText).collect { text ->
                if (!isEdited) _uiState.update { it.copy(text = text) }
            }
        }
        viewModelScope.launch {
            profileRepository.images.collect { photos -> _uiState.update { it.copy(photos = photos?.run { data.orEmpty().toList() }) } }
        }
        viewModelScope.launch {
            profileRepository.showProgressBar.collect { isSent -> _uiState.update { it.copy(isPhotoSent = isSent) } }
        }
        viewModelScope.launch {
            profileRepository.message.collect { event ->
                event?.getContentIfNotHandled()?.let { message -> _uiState.update { it.copy(message = message) } }
            }
        }
    }

    private fun toText(name: Resource<String>?, description: Resource<String>?) =
            name?.data?.let { ProfileText(it, description?.data.orEmpty()) }

    fun messageShown() = _uiState.update { it.copy(message = null) }

    fun editName(name: String) = edit { it.copy(name = name.take(MAX_NAME_LENGTH)) }

    /** Ignores lines above the limit, so that they do not cover the whole screen of other people. */
    fun editDescription(description: String) {
        if (description.lines().size <= MAX_LINES) edit { it.copy(description = description.take(MAX_DESCRIPTION_LENGTH)) }
    }

    private fun edit(change: (ProfileText) -> ProfileText) {
        val text = change(_uiState.value.text ?: return)
        isEdited = text != saved
        _uiState.update { it.copy(text = text) }
    }

    /**
     * Saves the edited text. Before the profile is loaded there is nothing to compare with,
     * and saving would replace it with empty fields.
     */
    fun saveText() {
        val saved = saved ?: return
        val text = _uiState.value.text ?: return
        if (!isEdited) return
        // Other people have to see some name
        val correct = ProfileText(text.name.trim().ifEmpty { saved.name }, text.description.trim())
        if (correct != saved) profileRepository.saveUserInformation(correct.name, correct.description)
        // From now on changes from another phone are shown
        isEdited = false
        _uiState.update { it.copy(text = correct) }
    }

    fun addPhoto(picture: Uri) {
        if (_uiState.value.photos.orEmpty().size >= MAX_PHOTOS) return
        viewModelScope.launch { profileRepository.addImage(picture) }
    }

    fun deletePhoto(position: Int) {
        profileRepository.setImagePosition(position)
        profileRepository.deleteImage()
    }

    fun movePhoto(from: Int, to: Int) = profileRepository.moveImage(from, to)

    companion object {
        const val MAX_NAME_LENGTH = 15
        const val MAX_DESCRIPTION_LENGTH = 200
        const val MAX_LINES = 5
        /** Older profiles can have more. */
        const val MAX_PHOTOS = 6
    }
}
