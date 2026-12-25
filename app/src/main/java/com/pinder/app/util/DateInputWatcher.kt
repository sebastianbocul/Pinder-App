package com.pinder.app.util

import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.Toast
import java.util.Calendar
import java.util.Locale

/** Formats a date as DD/MM/YYYY while it is typed. */
class DateInputWatcher(private val date: EditText) : TextWatcher {
    var isComplete = false
        private set
    private var current = ""

    override fun beforeTextChanged(text: CharSequence, start: Int, count: Int, after: Int) {}

    override fun onTextChanged(text: CharSequence, start: Int, before: Int, count: Int) {
        if (text.toString() == current) return
        isComplete = false
        try {
            val digits = text.replace(NOT_DIGITS, "")
            var cursor = digits.length + (2..minOf(digits.length, 5) step 2).count()
            // Fix for pressing delete next to a forward slash
            if (digits == current.replace(NOT_DIGITS, "")) cursor--
            val full = if (digits.length < 8) {
                digits + PATTERN.substring(digits.length)
            } else {
                correct(digits).also { isComplete = true }
            }
            current = "${full.substring(0, 2)}/${full.substring(2, 4)}/${full.substring(4, 8)}"
            date.setText(current)
            date.setSelection(cursor.coerceIn(0, current.length))
        } catch (e: Exception) {
            isComplete = false
            Toast.makeText(date.context, "Invalid date format", Toast.LENGTH_SHORT).show()
            date.setText("")
        }
    }

    override fun afterTextChanged(text: Editable) {}

    companion object {
        private const val PATTERN = "DDMMYYYY"
        private val NOT_DIGITS = Regex("[^\\d.]")

        /** Turns a date that does not exist into the nearest one that does. */
        @JvmStatic
        fun correct(digits: String): String {
            val month = digits.substring(2, 4).toInt().coerceIn(1, 12)
            val year = digits.substring(4, 8).toInt().coerceIn(1920, 2019)
            val lastDay = Calendar.getInstance().apply { clear(); set(year, month - 1, 1) }.getActualMaximum(Calendar.DATE)
            val day = digits.substring(0, 2).toInt().coerceIn(1, lastDay)
            return String.format(Locale.ROOT, "%02d%02d%02d", day, month, year)
        }
    }
}
