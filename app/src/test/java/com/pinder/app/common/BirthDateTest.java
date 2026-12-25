package com.pinder.app.common;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class BirthDateTest {
    @ParameterizedTest
    @ValueSource(strings = {"14/05/1997", "29/02/2004", "01/01/1920", "31/12/1969"})
    void savedDate_isTheSameAfterShowing(String date) {
        assertEquals(date, BirthDate.INSTANCE.toText(BirthDate.INSTANCE.toMillis(date)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "01/0M/YYYY", "31/02/2000", "05/00/2008"})
    void textWhichIsNotADate_isIgnored(String text) {
        assertNull(BirthDate.INSTANCE.toMillis(text));
    }

    @Test
    void adultToday_isAllowed_alsoInJanuary() {
        assertEquals("05/01/2009", latestAllowed(2027, Calendar.JANUARY, 5));
        assertEquals("25/12/2008", latestAllowed(2026, Calendar.DECEMBER, 25));
    }

    private static String latestAllowed(int year, int month, int day) {
        return BirthDate.INSTANCE.toText(BirthDate.INSTANCE.latestAllowed(new GregorianCalendar(year, month, day, 23, 30)));
    }
}
