package com.project.study.dto;

import com.project.study.model.StudyResourceType;

import java.time.Instant;

public record StudyResourceResponse(
        Long id,
        String title,
        String url,
        String description,
        StudyResourceType type,
        Instant sharedAt,
        Long groupId,
        String groupName,
        String sharedBy,
        boolean saved
) {
}
