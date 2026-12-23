package com.project.study.dto;

import java.time.Instant;

public record StudySessionRequest(
        String title,
        String description,
        Instant startsAt,
        Instant endsAt,
        String meetingUrl,
        Integer capacity,
        Long groupId
) {
}
