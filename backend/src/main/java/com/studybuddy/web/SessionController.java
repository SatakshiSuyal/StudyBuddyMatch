package com.studybuddy.web;

import com.studybuddy.model.StudySession;
import com.studybuddy.repo.StudySessionRepository;
import com.studybuddy.service.MatchService;
import com.studybuddy.web.dto.CreateSessionRequest;
import com.studybuddy.web.dto.PairRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    private final StudySessionRepository repository;
    private final MatchService matchService;

    public SessionController(StudySessionRepository repository, MatchService matchService) {
        this.repository = repository;
        this.matchService = matchService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudySession create(@Valid @RequestBody CreateSessionRequest body) {
        if (!body.windowStart().isBefore(body.windowEnd())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "windowStart must be before windowEnd");
        }
        StudySession s = new StudySession();
        s.setCourseCode(body.courseCode().trim());
        s.setTopic(body.topic().trim());
        s.setWindowStart(body.windowStart());
        s.setWindowEnd(body.windowEnd());
        s.setTags(body.tags() != null ? body.tags() : List.of());
        s.setLocation(body.location());
        s.setNotes(body.notes() != null ? body.notes() : List.of());
        s.setMeta(body.meta());
        s.setOwnerLabel(body.ownerLabel());
        return repository.save(s);
    }

    @GetMapping
    public List<StudySession> list(@RequestParam(required = false) String course) {
        if (course != null && !course.isBlank()) {
            return repository.findByCourseCodeIgnoreCase(course.trim());
        }
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public StudySession get(@PathVariable String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{id}/matches")
    public List<StudySession> matches(@PathVariable String id) {
        StudySession subject = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return matchService.findMatches(subject);
    }

    @PostMapping("/{id}/pair")
    public StudySession pair(@PathVariable String id, @Valid @RequestBody PairRequest body) {
        StudySession a = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        StudySession b = repository.findById(body.otherSessionId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (Objects.equals(a.getId(), b.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot pair with self");
        }
        if (a.getCourseCode() == null || b.getCourseCode() == null
                || !a.getCourseCode().equalsIgnoreCase(b.getCourseCode())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Courses must match");
        }
        if (!MatchService.windowsOverlap(a, b)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Time windows do not overlap");
        }
        if (a.getPairedWithSessionId() != null || b.getPairedWithSessionId() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "One or both sessions already paired");
        }
        a.setPairedWithSessionId(b.getId());
        b.setPairedWithSessionId(a.getId());
        repository.save(b);
        return repository.save(a);
    }
}
