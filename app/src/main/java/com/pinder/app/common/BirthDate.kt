package com.pinder.app.common

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.GregorianCalendar
import java.util.Locale
import java.util.TimeZone

/** Birth dates are saved as text, e.g. 14/05/1997, while the calendar on the screen uses midnights in UTC. */
object BirthDate {
    const val FIRST_YEAR = 1920
    private const val MIN_AGE = 18
    private val utc = TimeZone.getTimeZone("UTC")
    private fun format() = SimpleDateFormat("dd/MM/yyyy", Locale.ROOT).apply {
        timeZone = utc
        isLenient = false
    }

    /** Returns null when the text is not a date. */
    fun toMillis(date: String): Long? = try {
        format().parse(date)?.time
    } catch (e: ParseException) {
        null
    }

    fun toText(millis: Long): String = format().format(Date(millis))

    /** The birth date of somebody who becomes an adult today. */
    fun latestAllowed(today: Calendar = Calendar.getInstance()): Long {
        val date = GregorianCalendar(utc)
        date.clear()
        date.set(today.get(Calendar.YEAR) - MIN_AGE, today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH))
        return date.timeInMillis
    }
}
