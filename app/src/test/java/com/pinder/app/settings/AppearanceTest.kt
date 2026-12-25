package com.pinder.app.settings

import android.app.Application
import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.test.core.app.ApplicationProvider
import com.pinder.app.common.SharedPreferencesHelper
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class AppearanceTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @After
    fun bringBackTheDefault() = AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_UNSPECIFIED)

    @Test
    fun neverChosen_isTheSameAsThePhone() = assertEquals(Appearance.PHONE, Appearance.saved(context))

    @Test
    fun chosen_isRemembered() {
        for (appearance in Appearance.entries) {
            SharedPreferencesHelper.setAppearance(context, appearance.name)
            assertEquals(appearance, Appearance.saved(context))
        }
    }

    @Test
    fun unknown_isTheSameAsThePhone() {
        SharedPreferencesHelper.setAppearance(context, "PURPLE")
        assertEquals(Appearance.PHONE, Appearance.saved(context))
    }

    @Test
    @Config(sdk = [30])
    fun olderAndroid_isChangedByTheLibrary() {
        Appearance.DARK.show(context)
        assertEquals(AppCompatDelegate.MODE_NIGHT_YES, AppCompatDelegate.getDefaultNightMode())
        Appearance.PHONE.show(context)
        assertEquals(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM, AppCompatDelegate.getDefaultNightMode())
    }
}
