package com.studybuddy.service;

import com.studybuddy.model.StudySession;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MatchServiceTest {

    @Test
    void overlapTouchingBoundaries() {
        StudySession a = session("a", "10:00", "12:00");
        StudySession b = session("b", "12:00", "14:00");
        assertFalse(MatchService.windowsOverlap(a, b));
    }

    @Test
    void overlapPartial() {
        StudySession a = session("a", "10:00", "12:00");
        StudySession b = session("b", "11:00", "13:00");
        assertTrue(MatchService.windowsOverlap(a, b));
    }

    private static StudySession session(String id, String start, String end) {
        StudySession s = new StudySession();
        s.setId(id);
        s.setWindowStart(Instant.parse("2026-05-01T" + start + ":00Z"));
        s.setWindowEnd(Instant.parse("2026-05-01T" + end + ":00Z"));
        return s;
    }
}
