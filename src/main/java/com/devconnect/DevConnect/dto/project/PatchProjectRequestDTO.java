package com.devconnect.DevConnect.dto.project;

import java.util.List;

/** PATCH body: only non-null fields are applied; omitted fields and explicit nulls leave values unchanged. */
public record PatchProjectRequestDTO(
        String projectTitle,
        String description,
        String githubUrl,
        List<Long> techStackSkillIds) {
}
