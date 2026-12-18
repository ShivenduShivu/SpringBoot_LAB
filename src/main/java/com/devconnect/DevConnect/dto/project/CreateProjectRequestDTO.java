package com.devconnect.DevConnect.dto.project;

import java.util.List;

/** POST body. projectId and createdAt are server-controlled. ownerId must reference an existing developer. */
public record CreateProjectRequestDTO(
        String projectTitle,
        String description,
        String githubUrl,
        Long ownerId,
        List<Long> techStackSkillIds) {
}
