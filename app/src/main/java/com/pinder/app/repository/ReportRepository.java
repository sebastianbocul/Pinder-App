package com.pinder.app.repository;

import com.pinder.app.persistance.ReportFirebase;

public class ReportRepository {
    private final ReportFirebase reportFirebase;

    public ReportRepository(ReportFirebase reportFirebase) {
        this.reportFirebase = reportFirebase;
    }

    public void reportUser(String userId, String message, String date) {
        reportFirebase.reportUser(userId, message, date);
    }

    public void reportProblem(String message, String date) {
        reportFirebase.reportProblem(message, date);
    }
}
