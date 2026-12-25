package com.pinder.app.userprofile

import androidx.lifecycle.ViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReportViewModel(private val reportRepository: ReportRepository) : ViewModel() {
    /** @return false when there was nothing to send */
    fun reportUser(userId: String, message: String): Boolean {
        if (message.isBlank()) return false
        reportRepository.reportUser(userId, message.trim(), today())
        return true
    }

    /** @return false when there was nothing to send */
    fun reportProblem(message: String): Boolean {
        if (message.isBlank()) return false
        reportRepository.reportProblem(message.trim(), today())
        return true
    }

    private fun today() = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date())
}
