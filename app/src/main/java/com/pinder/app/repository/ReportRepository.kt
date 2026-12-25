package com.pinder.app.repository



interface ReportRepository {
    fun reportUser(userId: String, message: String, date: String)

    fun reportProblem(message: String, date: String)
}
