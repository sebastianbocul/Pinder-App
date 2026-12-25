package com.pinder.app.userprofile

interface ReportRepository {
    fun reportUser(userId: String, message: String, date: String)

    fun reportProblem(message: String, date: String)
}
