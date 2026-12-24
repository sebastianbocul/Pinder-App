package com.pinder.app.persistance;

import com.google.firebase.database.DatabaseReference;

import java.util.HashMap;
import java.util.Map;

public class ReportFirebase {
    private final DatabaseReference databaseReference;
    private final String currentUserId;

    public ReportFirebase(DatabaseReference databaseReference, String currentUserId) {
        this.databaseReference = databaseReference;
        this.currentUserId = currentUserId;
    }

    public void reportUser(String userId, String message, String date) {
        databaseReference.child("Reports").child(userId).push().setValue(report(currentUserId, message, date));
    }

    public void reportProblem(String message, String date) {
        databaseReference.child("BugsAndImprovements").push().setValue(report(currentUserId, message, date));
    }

    static Map<String, Object> report(String reportedBy, String message, String date) {
        Map<String, Object> report = new HashMap<>();
        report.put("reportedBy", reportedBy);
        report.put("message", message);
        report.put("date", date);
        return report;
    }
}
