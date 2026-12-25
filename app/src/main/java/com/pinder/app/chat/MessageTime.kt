package com.pinder.app.chat

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.pinder.app.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** For example "Today, 14:05", with the clock of 12 or 24 hours, as set in the phone. */
@Composable
internal fun describeTime(time: Long): String {
    val clock = format(time, if (DateFormat.is24HourFormat(LocalContext.current)) "HH:mm" else "h:mm a")
    val now = Calendar.getInstance()
    val thisYear = now.get(Calendar.YEAR)
    val today = now.timeInMillis
    now.add(Calendar.DAY_OF_MONTH, -1)
    val day = when {
        isSameDay(time, today) -> stringResource(R.string.chat_today)
        isSameDay(time, now.timeInMillis) -> stringResource(R.string.chat_yesterday)
        else -> format(time, if (format(time, "yyyy") == "$thisYear") "d MMM" else "d MMM yyyy")
    }
    return stringResource(R.string.chat_day_and_time, day, clock)
}

internal fun isSameDay(one: Long, other: Long) = format(one, "yyyyMMdd") == format(other, "yyyyMMdd")

/** In English, like the whole app. */
private fun format(time: Long, pattern: String) = SimpleDateFormat(pattern, Locale.ENGLISH).format(Date(time))
