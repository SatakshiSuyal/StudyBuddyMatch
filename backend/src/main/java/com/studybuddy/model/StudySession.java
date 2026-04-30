package com.studybuddy.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Flexible session document: tags, optional location, embedded notes, and arbitrary extras
 * without schema churn — good fit for MongoDB in a small demo app.
 */
@Document(collection = "sessions")
public class StudySession {

    @Id
    private String id;

    private String courseCode;
    private String topic;
    private Instant windowStart;
    private Instant windowEnd;

    private List<String> tags = new ArrayList<>();
    private String location;
    private List<ChatNote> notes = new ArrayList<>();

    /** Extra key/value fields per session (e.g. modality, building, exam week). */
    private Map<String, Object> meta;

    private String ownerLabel;

    /** When two students confirm, both sessions point at each other. */
    private String pairedWithSessionId;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public Instant getWindowStart() {
        return windowStart;
    }

    public void setWindowStart(Instant windowStart) {
        this.windowStart = windowStart;
    }

    public Instant getWindowEnd() {
        return windowEnd;
    }

    public void setWindowEnd(Instant windowEnd) {
        this.windowEnd = windowEnd;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags != null ? tags : new ArrayList<>();
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public List<ChatNote> getNotes() {
        return notes;
    }

    public void setNotes(List<ChatNote> notes) {
        this.notes = notes != null ? notes : new ArrayList<>();
    }

    public Map<String, Object> getMeta() {
        return meta;
    }

    public void setMeta(Map<String, Object> meta) {
        this.meta = meta;
    }

    public String getOwnerLabel() {
        return ownerLabel;
    }

    public void setOwnerLabel(String ownerLabel) {
        this.ownerLabel = ownerLabel;
    }

    public String getPairedWithSessionId() {
        return pairedWithSessionId;
    }

    public void setPairedWithSessionId(String pairedWithSessionId) {
        this.pairedWithSessionId = pairedWithSessionId;
    }
}
