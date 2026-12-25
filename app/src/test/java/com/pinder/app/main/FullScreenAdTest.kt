package com.pinder.app.main

// Ads are switched off, and their library is commented out in app/build.gradle
/*
import android.app.Activity
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.Mockito.mock
import org.mockito.Mockito.mockStatic
import org.mockito.Mockito.verify
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FullScreenAdTest {
    private val activity = Robolectric.buildActivity(Activity::class.java).get()
    private val requests = ArrayList<InterstitialAdLoadCallback>()
    private val events = ArrayList<String>()

    @Test
    fun loadedAd_isShownOnce_andTheActionWaitsForItsEnd() = withFakeAds {
        val fullScreenAd = FullScreenAd(activity)
        fullScreenAd.load()
        val ad = mock(InterstitialAd::class.java)
        requests.single().onAdLoaded(ad)

        fullScreenAd.show { events += "first" }
        verify(ad).show(activity)
        assertEquals(emptyList<String>(), events)
        val end = ArgumentCaptor.forClass(FullScreenContentCallback::class.java)
        verify(ad).fullScreenContentCallback = end.capture()
        end.value.onAdDismissedFullScreenContent()
        assertEquals(listOf("first"), events)
        assertEquals("the next ad is being loaded", 2, requests.size)

        fullScreenAd.show { events += "second" }
        assertEquals(listOf("first", "second"), events)
    }

    @Test
    fun withoutAnAd_theActionRunsAtOnce() = withFakeAds {
        FullScreenAd(activity).show { events += "done" }
        assertEquals(listOf("done"), events)
        assertEquals(1, requests.size)
    }

    private fun withFakeAds(test: () -> Unit) {
        mockStatic(InterstitialAd::class.java) { call ->
            if (call.method.name == "load") requests += call.arguments.last() as InterstitialAdLoadCallback
            null
        }.use { test() }
    }
}
*/
