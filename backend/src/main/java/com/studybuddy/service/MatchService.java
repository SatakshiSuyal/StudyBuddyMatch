package com.studybuddy.service;

import com.studybuddy.model.StudySession;
import com.studybuddy.repo.StudySessionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class MatchService {

    private final StudySessionRepository repository;

    public MatchService(StudySessionRepository repository) {
        this.repository = repository;
    }

    /**
     * Same course (case-insensitive) + overlapping time windows, excluding self and already-paired sessions.
     */
    public List<StudySession> findMatches(StudySession subject) {
        List<StudySession> sameCourse = repository.findByCourseCodeIgnoreCase(subject.getCourseCode());
        return sameCourse.stream()
                .filter(other -> !Objects.equals(other.getId(), subject.getId()))
                .filter(other -> other.getPairedWithSessionId() == null)
                .filter(other -> subject.getPairedWithSessionId() == null)
                .filter(other -> windowsOverlap(subject, other))
                .toList();
    }

    public static boolean windowsOverlap(StudySession a, StudySession b) {
        if (a.getWindowStart() == null || a.getWindowEnd() == null
                || b.getWindowStart() == null || b.getWindowEnd() == null) {
            return false;
        }
        return a.getWindowStart().isBefore(b.getWindowEnd())
                && b.getWindowStart().isBefore(a.getWindowEnd());
    }
}
