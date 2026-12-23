package com.project.study.dto;

import java.time.Instant;

public record StudySessionResponse(
        Long id,
        String title,
        String description,
        Instant startsAt,
        Instant endsAt,
        String meetingUrl,
        Integer capacity,
        int attendeeCount,
        boolean joined,
        boolean organizer,
        Long groupId,
        String groupName,
        String organizerName
) {
}
