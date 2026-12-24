package com.pinder.app.viewmodels;

import androidx.lifecycle.ViewModel;

import com.pinder.app.repository.ReportRepository;

import java.sql.Date;

public class ReportViewModel extends ViewModel {
    private final ReportRepository reportRepository;

    public ReportViewModel(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    /**
     * @return false when there was nothing to send
     */
    public boolean reportUser(String userId, String message) {
        if (message.trim().isEmpty()) return false;
        reportRepository.reportUser(userId, message.trim(), today());
        return true;
    }

    /**
     * @return false when there was nothing to send
     */
    public boolean reportProblem(String message) {
        if (message.trim().isEmpty()) return false;
        reportRepository.reportProblem(message.trim(), today());
        return true;
    }

    private static String today() {
        return new Date(System.currentTimeMillis()).toString();
    }
}
