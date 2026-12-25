package com.pinder.app.ui

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.pinder.app.R
import com.pinder.app.common.BirthDate
import java.util.Calendar

/** Allows only adults. The date can be written, or chosen in a calendar. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirthDateDialog(date: String, onClose: () -> Unit, onSave: (String) -> Unit) {
    val latest = remember { BirthDate.latestAllowed() }
    val years = BirthDate.FIRST_YEAR..Calendar.getInstance().get(Calendar.YEAR)
    val picker = rememberDatePickerState(
            initialSelectedDateMillis = BirthDate.toMillis(date),
            yearRange = years,
            initialDisplayMode = DisplayMode.Input,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= latest
            })
    // The saved date may come from before the age was checked
    val chosen = picker.selectedDateMillis?.takeIf { it <= latest }
    DatePickerDialog(onDismissRequest = onClose,
            confirmButton = {
                TextButton(onClick = { chosen?.let { onSave(BirthDate.toText(it)) } }, enabled = chosen != null) { Text(stringResource(R.string.save)) }
            },
            dismissButton = { TextButton(onClick = onClose) { Text(stringResource(R.string.cancel)) } }) { DatePicker(picker) }
}
