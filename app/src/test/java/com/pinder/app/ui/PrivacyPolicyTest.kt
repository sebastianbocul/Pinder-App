package com.pinder.app.ui

import java.io.File
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

/** Google Play needs the policy on a page, and people read it in the app. */
class PrivacyPolicyTest {
    private val inApp = File("src/main/res/values/privacypolicy.xml").readText().substringAfter("<![CDATA[").substringBefore("]]>").trim()

    @Test
    fun page_hasTheSameTextAsTheApp() {
        assertEquals(inApp, File("../docs/privacy-policy.html").readText().substringAfter("<main>").substringBefore("</main>").trim())
    }

    @Test
    fun services_areThoseWhichTheAppUses() {
        val build = File("build.gradle").readText()
        for (service in listOf("Crashlytics", "AdMob")) if (!build.contains(service, ignoreCase = true)) assertFalse(inApp.contains(service), service)
    }
}
