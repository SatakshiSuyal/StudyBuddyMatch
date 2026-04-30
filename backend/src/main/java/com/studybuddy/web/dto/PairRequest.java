package com.studybuddy.web.dto;

import jakarta.validation.constraints.NotBlank;

public record PairRequest(@NotBlank String otherSessionId) {
}
