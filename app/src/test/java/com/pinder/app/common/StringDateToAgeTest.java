package com.pinder.app.common;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class StringDateToAgeTest {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final StringDateToAge stringDateToAge = new StringDateToAge();

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 18, 20, 25, 30, 99})
    public void birthdayToday_countsTheFullYear(int age) {
        String birthDate = LocalDate.now().minusYears(age).format(FORMAT);
        assertEquals(age, stringDateToAge.stringDateToAgeOld(birthDate));
        assertEquals(age, stringDateToAge.stringDateToAgeOreo(birthDate));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 18, 20, 25, 30, 99})
    public void birthdayTomorrow_doesNotCountTheYearYet(int age) {
        String birthDate = LocalDate.now().minusYears(age).plusDays(1).format(FORMAT);
        assertEquals(age - 1, stringDateToAge.stringDateToAgeOld(birthDate));
        assertEquals(age - 1, stringDateToAge.stringDateToAgeOreo(birthDate));
    }

    @ParameterizedTest
    @CsvSource({
            "1990-04-05, 2020-04-04, 29",
            "1990-04-05, 2020-04-05, 30",
            "1990-04-05, 2020-12-31, 30",
            "2000-02-29, 2018-02-28, 17",
            "2000-02-29, 2018-03-01, 18"
    })
    public void calculateAge_betweenFixedDates(String birthDate, String currentDate, int expectedAge) {
        assertEquals(expectedAge, StringDateToAge.calculateAge(LocalDate.parse(birthDate), LocalDate.parse(currentDate)));
    }

    @Test
    public void calculateAge_missingDate_returnsZero() {
        assertEquals(0, StringDateToAge.calculateAge(null, LocalDate.now()));
    }
}
