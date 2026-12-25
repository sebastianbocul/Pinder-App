package com.pinder.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.pinder.app.ui.login.LocationPermissionScreen
import com.pinder.app.ui.theme.PinderTheme
import com.pinder.app.util.LocationPermission

class RequestLocationPermissionActivity : AppCompatActivity() {
    private var isDenied by mutableStateOf(false)
    private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted -> isDenied = !isGranted }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(lightSystemBar, lightSystemBar)
        setContent {
            PinderTheme { LocationPermissionScreen(isDenied, onAllow = { permission.launch(LocationPermission.PERMISSION) }, ::openSettings) }
        }
    }

    /** After the answer, and after coming back from the settings. */
    override fun onResume() {
        super.onResume()
        if (!LocationPermission.isGranted(this)) return
        startActivity(Intent(this, MainFragmentManager::class.java))
        finish()
    }

    private fun openSettings() =
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)))
}
