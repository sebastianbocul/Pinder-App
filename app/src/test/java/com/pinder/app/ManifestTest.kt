package com.pinder.app

import android.app.Application
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Libraries add their own lines to the manifest, so an update could bring something back. */
@RunWith(RobolectricTestRunner::class)
class ManifestTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    @Test
    fun permissionsForAds_areNotAsked() {
        val permissions = app.packageManager.getPackageInfo(app.packageName, PackageManager.GET_PERMISSIONS).requestedPermissions.orEmpty()
        assertEquals(emptyList<String>(), permissions.filter { it.contains("AD_ID") || it.contains("ADSERVICES") })
        assertEquals(true, "android.permission.ACCESS_COARSE_LOCATION" in permissions)
    }

    @Test
    fun facebookAndAnalytics_doNotFollowPeople() {
        val settings = app.packageManager.getApplicationInfo(app.packageName, PackageManager.GET_META_DATA).metaData
        for (name in listOf("com.facebook.sdk.AutoLogAppEventsEnabled", "com.facebook.sdk.AdvertiserIDCollectionEnabled",
                "google_analytics_adid_collection_enabled", "google_analytics_default_allow_ad_personalization_signals")) {
            assertEquals(name, false, settings.getBoolean(name, true))
        }
    }
}
