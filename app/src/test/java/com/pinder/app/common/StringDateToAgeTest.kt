package com.pinder.app.common

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

class StringDateToAgeTest {
    private val FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val stringDateToAge = StringDateToAge()

    @ParameterizedTest
    @ValueSource(ints = [0, 1, 18, 20, 25, 30, 99])
    fun birthdayToday_countsTheFullYear(age: Int) {
        val birthDate = LocalDate.now().minusYears(age.toLong()).format(FORMAT)
        assertEquals(age, stringDateToAge.stringDateToAgeOld(birthDate))
        assertEquals(age, stringDateToAge.stringDateToAgeOreo(birthDate))
    }

    @ParameterizedTest
    @ValueSource(ints = [1, 18, 20, 25, 30, 99])
    fun birthdayTomorrow_doesNotCountTheYearYet(age: Int) {
        val birthDate = LocalDate.now().minusYears(age.toLong()).plusDays(1).format(FORMAT)
        assertEquals(age - 1, stringDateToAge.stringDateToAgeOld(birthDate))
        assertEquals(age - 1, stringDateToAge.stringDateToAgeOreo(birthDate))
    }

    @ParameterizedTest
    @CsvSource(
            "1990-04-05, 2020-04-04, 29",
            "1990-04-05, 2020-04-05, 30",
            "1990-04-05, 2020-12-31, 30",
            "2000-02-29, 2018-02-28, 17",
            "2000-02-29, 2018-03-01, 18")
    fun calculateAge_betweenFixedDates(birthDate: String, currentDate: String, expectedAge: Int) {
        assertEquals(expectedAge, StringDateToAge.calculateAge(LocalDate.parse(birthDate), LocalDate.parse(currentDate)))
    }

    @Test
    fun calculateAge_missingDate_returnsZero() {
        assertEquals(0, StringDateToAge.calculateAge(null, LocalDate.now()))
    }
}
