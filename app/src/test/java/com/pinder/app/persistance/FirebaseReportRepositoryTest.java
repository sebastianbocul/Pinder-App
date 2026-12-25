package com.pinder.app.persistance;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FirebaseReportRepositoryTest {
    @Test
    void report_hasTheFieldsRequiredByTheDatabaseRules() {
        Map<String, Object> report = FirebaseReportRepository.report("me", "Rude messages", "2026-12-25");

        assertEquals(new HashSet<>(Arrays.asList("reportedBy", "message", "date")), report.keySet());
        assertEquals("me", report.get("reportedBy"));
    }
}
