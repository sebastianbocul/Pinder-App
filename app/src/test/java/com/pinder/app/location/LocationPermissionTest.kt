package com.pinder.app.location

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import com.pinder.app.login.RequestLocationPermissionActivity
import com.pinder.app.login.StartScreen
import com.pinder.app.main.MainActivity
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyInt
import org.mockito.ArgumentMatchers.eq
import org.mockito.Mockito.mock
import org.mockito.Mockito.mockConstruction
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when` as whenever

/**
 * The permission, and the first screen, which depends on it.
 */
class LocationPermissionTest {
    @Test
    fun approximateLocation_isEnough() {
        assertTrue(LocationPermission.isGranted(phone(Context::class.java, PackageManager.PERMISSION_GRANTED)))
        assertFalse(LocationPermission.isGranted(phone(Context::class.java, PackageManager.PERMISSION_DENIED)))
    }

    @Test
    fun withPermission_theMainScreenIsOpened() {
        assertEquals(listOf(MainActivity::class.java), openedScreens(PackageManager.PERMISSION_GRANTED))
    }

    @Test
    fun withoutPermission_theAppAsksForIt() {
        assertEquals(listOf(RequestLocationPermissionActivity::class.java), openedScreens(PackageManager.PERMISSION_DENIED))
    }

    private fun openedScreens(permission: Int): List<Any?> {
        val screens = mutableListOf<Any?>()
        val activity = phone(Activity::class.java, permission)
        mockConstruction(Intent::class.java) { _, call -> screens.add(call.arguments()[1]) }.use { StartScreen.open(activity) }
        verify(activity).startActivity(any())
        return screens
    }

    private fun <T : Context> phone(type: Class<T>, permission: Int): T {
        val context = mock(type)
        whenever(context.checkPermission(any(), anyInt(), anyInt())).thenReturn(PackageManager.PERMISSION_DENIED)
        whenever(context.checkPermission(eq(Manifest.permission.ACCESS_COARSE_LOCATION), anyInt(), anyInt())).thenReturn(permission)
        return context
    }
}
