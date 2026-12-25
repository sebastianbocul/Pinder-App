package com.pinder.app.main

// Ads are switched off, and their library is commented out in app/build.gradle
/*
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.pinder.app.R

/** As wide as the screen. Emulators get test ads automatically. */
@Composable
fun AdBanner() {
    val context = LocalContext.current
    val width = LocalConfiguration.current.screenWidthDp
    val size = remember(context, width) { AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, width) }
    val unit = stringResource(R.string.banner_ad)
    AndroidView(modifier = Modifier.fillMaxWidth().height(size.height.dp),
            factory = {
                AdView(it).apply {
                    setAdSize(size)
                    adUnitId = unit
                    loadAd(AdRequest.Builder().build())
                }
            },
            onRelease = AdView::destroy)
}
*/
