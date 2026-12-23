package com.project.study.dto;

import java.time.Instant;

public record FocusLogResponse(Long id, Integer durationMinutes, String subject, String note, Instant completedAt) {
}
