package com.pinder.app.location;

import com.pinder.app.login.RequestLocationPermissionActivity;
import com.pinder.app.login.StartScreen;
import com.pinder.app.main.MainActivity;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;


import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The permission, and the first screen, which depends on it.
 */
class LocationPermissionTest {
    @Test
    void approximateLocation_isEnough() {
        assertTrue(LocationPermission.isGranted(context(Context.class, PackageManager.PERMISSION_GRANTED)));
        assertFalse(LocationPermission.isGranted(context(Context.class, PackageManager.PERMISSION_DENIED)));
    }

    @Test
    void withPermission_theMainScreenIsOpened() {
        assertEquals(Collections.singletonList(MainActivity.class), openedScreens(PackageManager.PERMISSION_GRANTED));
    }

    @Test
    void withoutPermission_theAppAsksForIt() {
        assertEquals(Collections.singletonList(RequestLocationPermissionActivity.class), openedScreens(PackageManager.PERMISSION_DENIED));
    }

    private static List<Object> openedScreens(int permission) {
        List<Object> screens = new ArrayList<>();
        Activity activity = context(Activity.class, permission);
        try (MockedConstruction<Intent> ignored = mockConstruction(Intent.class, (intent, call) -> screens.add(call.arguments().get(1)))) {
            StartScreen.open(activity);
        }
        verify(activity).startActivity(any());
        return screens;
    }

    private static <T extends Context> T context(Class<T> type, int permission) {
        T context = mock(type);
        when(context.checkPermission(any(), anyInt(), anyInt())).thenReturn(PackageManager.PERMISSION_DENIED);
        when(context.checkPermission(eq(Manifest.permission.ACCESS_COARSE_LOCATION), anyInt(), anyInt())).thenReturn(permission);
        return context;
    }
}
