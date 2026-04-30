package com.studybuddy.web.dto;

import com.studybuddy.model.ChatNote;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record CreateSessionRequest(
        @NotBlank String courseCode,
        @NotBlank String topic,
        @NotNull Instant windowStart,
        @NotNull Instant windowEnd,
        List<String> tags,
        String location,
        List<ChatNote> notes,
        Map<String, Object> meta,
        String ownerLabel
) {
}
