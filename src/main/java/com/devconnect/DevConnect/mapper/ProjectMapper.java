package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.model.Project;

public final class ProjectMapper {

    private ProjectMapper() {}

    public static ProjectResponse toResponse(Project p) {
        return new ProjectResponse(
                p.getProjectId(), p.getProjectTitle(), p.getDescription(), p.getGithubUrl(),
                DeveloperMapper.toSummary(p.getOwner()),
                DeveloperMapper.toSkillSummaries(p.getTechStack()),
                p.getCreatedAt());
    }
}
