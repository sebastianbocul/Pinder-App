package com.pinder.app

import android.content.Context
import android.content.SharedPreferences
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.anyInt
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when` as whenever

/** Shared preferences kept in memory. Only text is stored, the app has nothing else in them. */
class FakePreferences {
    val values = mutableMapOf<String, String?>()
    val preferences: SharedPreferences = mock(SharedPreferences::class.java)

    /** A context in which every preferences file is this one. */
    val context: Context = mock(Context::class.java)

    init {
        val editor = mock(SharedPreferences.Editor::class.java)
        whenever(editor.putString(anyString(), any())).thenAnswer {
            values[it.getArgument(0)] = it.getArgument(1)
            editor
        }
        whenever(preferences.edit()).thenReturn(editor)
        whenever(preferences.getString(anyString(), any())).thenAnswer { values[it.getArgument(0)] ?: it.getArgument(1) }
        whenever(context.getSharedPreferences(anyString(), anyInt())).thenReturn(preferences)
    }
}
