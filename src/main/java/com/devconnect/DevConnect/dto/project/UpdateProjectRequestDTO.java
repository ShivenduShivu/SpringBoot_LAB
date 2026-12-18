package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * PUT body: full replacement of the editable fields. The owner is not changed by updates.
 * Omitted optional fields (githubUrl, techStackSkillIds) are cleared.
 */
public record UpdateProjectRequestDTO(
        String projectTitle,
        String description,
        String githubUrl,
        List<Long> techStackSkillIds) {
}
