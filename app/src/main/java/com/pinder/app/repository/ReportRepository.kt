package com.pinder.app.repository

import com.pinder.app.persistance.ReportFirebase

class ReportRepository(private val reportFirebase: ReportFirebase) {
    fun reportUser(userId: String, message: String, date: String) = reportFirebase.reportUser(userId, message, date)

    fun reportProblem(message: String, date: String) = reportFirebase.reportProblem(message, date)
}
