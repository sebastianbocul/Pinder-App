package com.pinder.app.common

import android.os.Build
import androidx.annotation.RequiresApi
import java.text.ParseException
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale

class StringDateToAge {
    fun stringDateToAge(date: String): Int =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) stringDateToAgeOreo(date) else stringDateToAgeOld(date)

    fun stringDateToAgeOld(date: String): Int {
        val birth = Calendar.getInstance()
        try {
            birth.time = SimpleDateFormat("dd/MM/yyyy", Locale.ROOT).parse(date)!!
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        val today = Calendar.getInstance()
        val years = today.get(Calendar.YEAR) - birth.get(Calendar.YEAR)
        val hadBirthday = compareValuesBy(today, birth, { it.get(Calendar.MONTH) }, { it.get(Calendar.DAY_OF_MONTH) }) >= 0
        return if (hadBirthday) years else years - 1
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun stringDateToAgeOreo(date: String): Int =
            calculateAge(LocalDate.parse(date, DateTimeFormatter.ofPattern("d/MM/yyyy")), LocalDate.now())

    companion object {
        @JvmStatic
        @RequiresApi(Build.VERSION_CODES.O)
        fun calculateAge(birthDate: LocalDate?, currentDate: LocalDate?): Int =
                if (birthDate == null || currentDate == null) 0 else Period.between(birthDate, currentDate).years
    }
}
