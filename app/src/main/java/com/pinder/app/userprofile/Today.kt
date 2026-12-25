package com.pinder.app.userprofile

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** The way dates of reports are saved. */
fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date())
