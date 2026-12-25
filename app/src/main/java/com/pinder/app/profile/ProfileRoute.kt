package com.pinder.app.profile

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pinder.app.R

@Composable
fun ProfileRoute(onBack: () -> Unit, viewModel: ProfileViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // Also when the app goes to the background, which may be the last chance to save
    LifecycleResumeEffect(viewModel) { onPauseOrDispose { viewModel.saveText() } }
    ShowMessage(state.message, viewModel::messageShown)
    val photoActions = PhotoActions(
            onAdd = rememberPhotoPicker(viewModel::addPhoto),
            onDelete = viewModel::deletePhoto,
            onMakeMain = viewModel::makePhotoMain)
    ProfileScreen(state.text, state.photos, state.isPhotoSent, photoActions, viewModel::editName, viewModel::editDescription, onBack)
}

/** The first photo of somebody who has just registered. */
@Composable
fun FirstPhotoRoute(onDone: () -> Unit, viewModel: ProfileViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ShowMessage(state.message, viewModel::messageShown)
    FirstPhotoScreen(state.photos?.firstOrNull(), state.isPhotoSent, onChoose = rememberPhotoPicker(viewModel::addPhoto), onDone)
}

@Composable
private fun ShowMessage(message: ProfileMessage?, onShown: () -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(message) {
        if (message == null) return@LaunchedEffect
        Toast.makeText(context, describe(message), Toast.LENGTH_SHORT).show()
        onShown()
    }
}

/** Gives what opens the list of photos on the phone. */
@Composable
private fun rememberPhotoPicker(onChosen: (Uri) -> Unit): () -> Unit {
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { photo -> if (photo != null) onChosen(photo) }
    return { picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }
}

@StringRes
private fun describe(message: ProfileMessage) = when (message) {
    ProfileMessage.IMAGE_ADDED -> R.string.profile_photo_added
    ProfileMessage.IMAGE_NOT_ADDED -> R.string.profile_photo_not_added
    ProfileMessage.IMAGE_DELETED -> R.string.profile_photo_deleted
    ProfileMessage.IMAGE_NOT_DELETED -> R.string.profile_photo_not_deleted
    ProfileMessage.PROFILE_PICTURE_CHANGED -> R.string.profile_main_photo_changed
}
