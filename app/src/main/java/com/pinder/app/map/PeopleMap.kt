package com.pinder.app.map

// The map is switched off, and its libraries are commented out in app/build.gradle
/*
import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.request.transformations
import coil3.toBitmap
import coil3.transform.CircleCropTransformation
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.ComposeMapColorScheme
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.GoogleMapComposable
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import com.pinder.app.R
import com.pinder.app.location.ApproximateLocation

@Composable
fun PeopleMap(me: MapUser?, matches: List<MapUser>, onSelect: (MapUser?) -> Unit) {
    val camera = rememberCameraPositionState()
    var isCameraOnMe by rememberSaveable { mutableStateOf(false) }
    GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = camera,
            uiSettings = MapUiSettings(zoomControlsEnabled = false, mapToolbarEnabled = false),
            contentPadding = WindowInsets.safeDrawing.asPaddingValues(),
            onMapClick = { onSelect(null) },
            mapColorScheme = if (isSystemInDarkTheme()) ComposeMapColorScheme.DARK else ComposeMapColorScheme.LIGHT) {
        if (me != null) {
            LaunchedEffect(Unit) {
                // Only once, so that the map does not move away from what is being looked at
                if (isCameraOnMe) return@LaunchedEffect
                isCameraOnMe = true
                camera.animate(CameraUpdateFactory.newLatLngZoom(LatLng(me.latitude, me.longitude), 13f))
            }
            Marker(state = rememberUpdatedMarkerState(LatLng(me.latitude, me.longitude)),
                    contentDescription = stringResource(R.string.map_me),
                    icon = remember { BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_MAGENTA) },
                    onClick = {
                        onSelect(me)
                        false
                    })
        }
        for (match in matches) key(match.userId) { MatchMarker(match) { onSelect(match) } }
    }
}

@Composable
@GoogleMapComposable
private fun MatchMarker(match: MapUser, onClick: () -> Unit) {
    val context = LocalContext.current
    val size = with(LocalDensity.current) { 48.dp.roundToPx() }
    val icon by produceState<BitmapDescriptor?>(null, match.profileImageUrl) {
        value = loadIcon(context, match.profileImageUrl.takeIf { it != "default" }, size) ?: loadIcon(context, R.drawable.ic_profile_hq, size)
    }
    // Without a picture it would look like my marker
    if (icon == null) return
    Marker(state = rememberUpdatedMarkerState(ApproximateLocation.getMarkerPosition(match.userId, match.latitude, match.longitude)),
            contentDescription = match.name,
            icon = icon,
            onClick = {
                onClick()
                false
            })
}

/** Returns null when there is no such picture or it cannot be loaded. */
private suspend fun loadIcon(context: Context, picture: Any?, size: Int): BitmapDescriptor? {
    val request = ImageRequest.Builder(context)
            .data(picture ?: return null)
            .size(size)
            .transformations(CircleCropTransformation())
            // A map cannot draw bitmaps that are only in the memory of the graphics card
            .allowHardware(false)
            .build()
    val image = SingletonImageLoader.get(context).execute(request).image ?: return null
    return BitmapDescriptorFactory.fromBitmap(image.toBitmap())
}
*/
