package com.pinder.app;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Shared preferences kept in memory. Only text is stored, the app has nothing else in them.
 */
public class FakePreferences {
    public final Map<String, String> values = new HashMap<>();
    public final SharedPreferences preferences = mock(SharedPreferences.class);
    /** A context in which every preferences file is this one. */
    public final Context context = mock(Context.class);

    public FakePreferences() {
        SharedPreferences.Editor editor = mock(SharedPreferences.Editor.class);
        when(editor.putString(anyString(), any())).thenAnswer(call -> {
            values.put(call.getArgument(0), call.getArgument(1));
            return editor;
        });
        when(preferences.edit()).thenReturn(editor);
        when(preferences.getString(anyString(), any())).thenAnswer(call -> values.getOrDefault(call.getArgument(0), call.getArgument(1)));
        when(context.getSharedPreferences(anyString(), anyInt())).thenReturn(preferences);
    }
}
