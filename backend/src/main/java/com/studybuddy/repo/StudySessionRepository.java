package com.studybuddy.repo;

import com.studybuddy.model.StudySession;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface StudySessionRepository extends MongoRepository<StudySession, String> {

    List<StudySession> findByCourseCodeIgnoreCase(String courseCode);
}
