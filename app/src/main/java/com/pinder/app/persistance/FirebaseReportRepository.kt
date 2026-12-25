package com.pinder.app.persistance

import com.google.firebase.database.DatabaseReference
import com.pinder.app.repository.ReportRepository

class FirebaseReportRepository(private val databaseReference: DatabaseReference, private val currentUserId: String) : ReportRepository {
    override fun reportUser(userId: String, message: String, date: String) {
        databaseReference.child("Reports").child(userId).push().setValue(report(currentUserId, message, date))
    }

    override fun reportProblem(message: String, date: String) {
        databaseReference.child("BugsAndImprovements").push().setValue(report(currentUserId, message, date))
    }

    companion object {
        @JvmStatic
        fun report(reportedBy: String, message: String, date: String): Map<String, Any> =
                mapOf("reportedBy" to reportedBy, "message" to message, "date" to date)
    }
}
