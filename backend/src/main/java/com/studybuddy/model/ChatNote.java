package com.studybuddy.model;

import java.time.Instant;

public record ChatNote(String author, String text, Instant at) {
}
