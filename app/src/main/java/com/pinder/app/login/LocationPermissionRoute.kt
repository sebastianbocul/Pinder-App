package com.pinder.app.login

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.pinder.app.location.LocationPermission

@Composable
fun LocationPermissionRoute(onAllowed: () -> Unit) {
    val context = LocalContext.current
    var isDenied by rememberSaveable { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(RequestPermission()) { isGranted -> isDenied = !isGranted }
    // After the answer, and after coming back from the settings
    LifecycleResumeEffect(Unit) {
        if (LocationPermission.isGranted(context)) onAllowed()
        onPauseOrDispose {}
    }
    LocationPermissionScreen(isDenied,
            onAllow = { permission.launch(LocationPermission.PERMISSION) },
            onOpenSettings = {
                context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)))
            })
}
