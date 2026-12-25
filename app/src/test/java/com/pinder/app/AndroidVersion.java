package com.pinder.app;

import android.os.Build;

import java.lang.reflect.Field;

/**
 * Unit tests have no Android, so Build.VERSION.SDK_INT is 0 and code for very old phones runs.
 * This lets a test check what happens on a real one.
 */
public class AndroidVersion {
    public static void set(int version) {
        try {
            // The field is final, and only Unsafe can change it
            Class<?> type = Class.forName("sun.misc.Unsafe");
            Field instance = type.getDeclaredField("theUnsafe");
            instance.setAccessible(true);
            Object unsafe = instance.get(null);
            Field field = Build.VERSION.class.getField("SDK_INT");
            Object base = type.getMethod("staticFieldBase", Field.class).invoke(unsafe, field);
            long offset = (long) type.getMethod("staticFieldOffset", Field.class).invoke(unsafe, field);
            type.getMethod("putInt", Object.class, long.class, int.class).invoke(unsafe, base, offset, version);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
