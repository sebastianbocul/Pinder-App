package com.pinder.app.common

import java.util.Calendar
import java.util.GregorianCalendar
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class BirthDateTest {
    @ParameterizedTest
    @ValueSource(strings = ["14/05/1997", "29/02/2004", "01/01/1920", "31/12/1969"])
    fun savedDate_isTheSameAfterShowing(date: String) {
        assertEquals(date, BirthDate.toText(BirthDate.toMillis(date)!!))
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "01/0M/YYYY", "31/02/2000", "05/00/2008"])
    fun textWhichIsNotADate_isIgnored(text: String) {
        assertNull(BirthDate.toMillis(text))
    }

    @Test
    fun adultToday_isAllowed_alsoInJanuary() {
        assertEquals("05/01/2009", latestAllowed(2027, Calendar.JANUARY, 5))
        assertEquals("25/12/2008", latestAllowed(2026, Calendar.DECEMBER, 25))
    }

    private fun latestAllowed(year: Int, month: Int, day: Int): String {
        return BirthDate.toText(BirthDate.latestAllowed(GregorianCalendar(year, month, day, 23, 30)))
    }
}
