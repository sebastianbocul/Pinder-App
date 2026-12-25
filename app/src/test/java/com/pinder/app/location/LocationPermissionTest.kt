package com.pinder.app.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyInt
import org.mockito.ArgumentMatchers.eq
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when` as whenever

class LocationPermissionTest {
    @Test
    fun approximateLocation_isEnough() {
        assertTrue(LocationPermission.isGranted(phone(Context::class.java, PackageManager.PERMISSION_GRANTED)))
        assertFalse(LocationPermission.isGranted(phone(Context::class.java, PackageManager.PERMISSION_DENIED)))
    }

    private fun <T : Context> phone(type: Class<T>, permission: Int): T {
        val context = mock(type)
        whenever(context.checkPermission(any(), anyInt(), anyInt())).thenReturn(PackageManager.PERMISSION_DENIED)
        whenever(context.checkPermission(eq(Manifest.permission.ACCESS_COARSE_LOCATION), anyInt(), anyInt())).thenReturn(permission)
        return context
    }
}
