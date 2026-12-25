package com.pinder.app.persistance;

import com.pinder.app.FakeFirebase;
import com.pinder.app.notifications.FirebaseMessaging;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class FirebaseReportRepositorySavingTest {
    private final FakeFirebase firebase = new FakeFirebase("me");

    @AfterEach
    void tearDown() {
        firebase.close();
    }

    @Test
    void reports_areSavedSeparately() {
        FirebaseReportRepository reports = new FirebaseReportRepository(firebase.database, "me");
        reports.reportUser("adam", "Spam", "2026-01-01");
        reports.reportProblem("Crash", "2026-01-02");

        assertEquals("Spam", firebase.get("Reports/adam/pushed1/message"));
        assertEquals("me", firebase.get("Reports/adam/pushed1/reportedBy"));
        assertEquals("Crash", firebase.get("BugsAndImprovements/pushed2/message"));
        assertEquals("2026-01-02", firebase.get("BugsAndImprovements/pushed2/date"));
    }

    @Test
    void newNotificationToken_isSavedOnlyForASignedInUser() {
        new FirebaseMessaging().onNewToken("token1");
        assertEquals("token1", firebase.get("Tokens/me/token"));

        firebase.set("Tokens", null);
        firebase.auth.signOut();
        new FirebaseMessaging().onNewToken("token2");
        assertNull(firebase.get("Tokens"));
    }
}
