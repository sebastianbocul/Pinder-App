package com.pinder.app.userprofile

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class FirebaseReportRepositoryTest {
    @Test
    fun report_hasTheFieldsRequiredByTheDatabaseRules() {
        val report: Map<String, Any?> = FirebaseReportRepository.report("me", "Rude messages", "2026-12-25")

        assertEquals(setOf("reportedBy", "message", "date"), report.keys)
        assertEquals("me", report.get("reportedBy"))
    }
}
