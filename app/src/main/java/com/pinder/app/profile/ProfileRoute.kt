package com.pinder.app.profile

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
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // Also when the app goes to the background, which may be the last chance to save
    LifecycleResumeEffect(viewModel) { onPauseOrDispose { viewModel.saveText() } }
    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        Toast.makeText(context, describe(message), Toast.LENGTH_SHORT).show()
        viewModel.messageShown()
    }
    val photoPicker = rememberLauncherForActivityResult(PickVisualMedia()) { photo -> if (photo != null) viewModel.addPhoto(photo) }
    val photoActions = PhotoActions(
            onAdd = { photoPicker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
            onDelete = viewModel::deletePhoto,
            onMakeMain = viewModel::makePhotoMain)
    ProfileScreen(state.text, state.photos, state.isPhotoSent, photoActions, viewModel::editName, viewModel::editDescription, onBack)
}

@StringRes
private fun describe(message: ProfileMessage) = when (message) {
    ProfileMessage.IMAGE_ADDED -> R.string.profile_photo_added
    ProfileMessage.IMAGE_NOT_ADDED -> R.string.profile_photo_not_added
    ProfileMessage.IMAGE_DELETED -> R.string.profile_photo_deleted
    ProfileMessage.IMAGE_NOT_DELETED -> R.string.profile_photo_not_deleted
    ProfileMessage.PROFILE_PICTURE_CHANGED -> R.string.profile_main_photo_changed
}
