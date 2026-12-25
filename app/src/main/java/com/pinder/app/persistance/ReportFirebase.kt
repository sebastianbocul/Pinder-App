package com.pinder.app.persistance

import com.google.firebase.database.DatabaseReference

class ReportFirebase(private val databaseReference: DatabaseReference, private val currentUserId: String) {
    fun reportUser(userId: String, message: String, date: String) {
        databaseReference.child("Reports").child(userId).push().setValue(report(currentUserId, message, date))
    }

    fun reportProblem(message: String, date: String) {
        databaseReference.child("BugsAndImprovements").push().setValue(report(currentUserId, message, date))
    }

    companion object {
        @JvmStatic
        fun report(reportedBy: String, message: String, date: String): Map<String, Any> =
                mapOf("reportedBy" to reportedBy, "message" to message, "date" to date)
    }
}
