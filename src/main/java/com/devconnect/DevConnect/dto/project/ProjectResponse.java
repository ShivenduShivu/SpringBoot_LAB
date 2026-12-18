package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.common.DeveloperSummary;
import com.devconnect.DevConnect.dto.common.SkillSummary;

import java.time.LocalDateTime;
import java.util.List;

public record ProjectResponse(
        Long projectId,
        String projectTitle,
        String description,
        String githubUrl,
        DeveloperSummary owner,
        List<SkillSummary> techStack,
        LocalDateTime createdAt) {
}
