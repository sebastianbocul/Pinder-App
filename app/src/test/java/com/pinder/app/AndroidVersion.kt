package com.pinder.app

import android.os.Build
import java.lang.reflect.Field

/**
 * Unit tests have no Android, so Build.VERSION.SDK_INT is 0 and code for very old phones runs.
 * This lets a test check what happens on a real one.
 */
object AndroidVersion {
    fun set(version: Int) {
        // The field is final, and only Unsafe can change it
        val type = Class.forName("sun.misc.Unsafe")
        val unsafe = type.getDeclaredField("theUnsafe").apply { isAccessible = true }.get(null)
        val field = Build.VERSION::class.java.getField("SDK_INT")
        val base = type.getMethod("staticFieldBase", Field::class.java).invoke(unsafe, field)
        val offset = type.getMethod("staticFieldOffset", Field::class.java).invoke(unsafe, field)
        type.getMethod("putInt", Any::class.java, Long::class.java, Int::class.java).invoke(unsafe, base, offset, version)
    }
}
