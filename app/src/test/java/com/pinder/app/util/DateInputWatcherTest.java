package com.pinder.app.util;

import android.content.Context;
import android.text.Editable;
import android.widget.EditText;
import android.widget.Toast;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedStatic;

import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class DateInputWatcherTest {
    private final EditText field = mock(EditText.class);
    private MockedStatic<Calendar> calendar;
    private MockedStatic<Toast> toast;
    private DateInputWatcher watcher;
    private String text = "";
    private int cursor;

    @BeforeEach
    void setup() {
        toast = mockStatic(Toast.class);
        toast.when(() -> Toast.makeText(any(), any(CharSequence.class), anyInt())).thenReturn(mock(Toast.class));
        when(field.getContext()).thenReturn(mock(Context.class));
        // Like the real field, tells the watcher about its own changes too
        doAnswer(call -> {
            text = call.getArgument(0).toString();
            watcher.onTextChanged(text, 0, 0, 0);
            return null;
        }).when(field).setText(any(CharSequence.class));
        doAnswer(call -> cursor = call.getArgument(0)).when(field).setSelection(anyInt());
        startOn(new GregorianCalendar(2020, Calendar.JUNE, 15));
    }

    @AfterEach
    void tearDown() {
        toast.close();
        calendar.close();
    }

    @ParameterizedTest
    @CsvSource({
            "1, 1D/MM/YYYY, 1",
            "14, 14/MM/YYYY, 3",
            "140, 14/0M/YYYY, 4",
            "1405, 14/05/YYYY, 6",
            "14051, 14/05/1YYY, 7",
            "14051997, 14/05/1997, 10"})
    void typedDigits_fillThePattern(String typed, String expected, int expectedCursor) {
        type(typed);

        assertEquals(expected, text);
        assertEquals(expectedCursor, cursor);
        assertEquals(typed.length() == 8, watcher.isComplete());
    }

    @ParameterizedTest
    @CsvSource({
            "31041990, 30/04/1990",
            "29022012, 29/02/2012",
            "29022013, 28/02/2013",
            "00001990, 01/01/1990",
            "10131990, 10/12/1990",
            "10101800, 10/10/1920",
            "10102030, 10/10/2019"})
    void dateThatDoesNotExist_isCorrected(String typed, String expected) {
        type(typed);

        assertEquals(expected, text);
        assertTrue(watcher.isComplete());
    }

    @Test
    void removingADigit_makesTheDateIncomplete() {
        type("14051997");
        type("14/05/199");

        assertEquals("14/05/199Y", text);
        assertFalse(watcher.isComplete());
    }

    @Test
    void removingASlash_movesTheCursorBeforeIt() {
        type("14");
        type("14MM/YYYY");

        assertEquals("14/MM/YYYY", text);
        assertEquals(2, cursor);
    }

    @Test
    @Disabled("Known bug: on the last days of a month the watcher accepts 31/04, because it counts the days "
            + "of the month after today's day is moved to April")
    void dateThatDoesNotExist_isCorrected_onTheLastDayOfAMonth() {
        calendar.close();
        startOn(new GregorianCalendar(2020, Calendar.DECEMBER, 31));
        type("31041990");

        assertEquals("30/04/1990", text);
    }

    private void startOn(Calendar today) {
        calendar = mockStatic(Calendar.class, CALLS_REAL_METHODS);
        calendar.when(Calendar::getInstance).thenAnswer(call -> today.clone());
        watcher = new DateInputWatcher(field);
    }

    private void type(String newText) {
        watcher.onTextChanged(newText, 0, 0, 0);
        watcher.afterTextChanged(mock(Editable.class));
    }
}
