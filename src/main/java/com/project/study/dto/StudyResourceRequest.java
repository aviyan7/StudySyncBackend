package com.project.study.dto;

import com.project.study.model.StudyResourceType;

public record StudyResourceRequest(
        String title,
        String url,
        String description,
        StudyResourceType type,
        Long groupId
) {
}
