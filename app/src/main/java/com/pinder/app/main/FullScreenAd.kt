package com.pinder.app.main

// Ads are switched off, and their library is commented out in app/build.gradle
/*
import android.app.Activity
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.pinder.app.R

/** Keeps the next ad loaded. */
class FullScreenAd(private val activity: Activity) {
    private var loaded: InterstitialAd? = null

    fun load() = InterstitialAd.load(activity, activity.getString(R.string.full_screen_ad), AdRequest.Builder().build(), object : InterstitialAdLoadCallback() {
        override fun onAdLoaded(ad: InterstitialAd) {
            loaded = ad
        }
    })

    /** @param afterAd runs when the ad is closed, or at once when there is no ad to show */
    fun show(afterAd: () -> Unit) {
        val ad = loaded
        // An ad can be shown only once
        loaded = null
        if (ad == null) return finish(afterAd)
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() = finish(afterAd)

            override fun onAdFailedToShowFullScreenContent(error: AdError) = finish(afterAd)
        }
        ad.show(activity)
    }

    private fun finish(afterAd: () -> Unit) {
        load()
        afterAd()
    }
}
*/
