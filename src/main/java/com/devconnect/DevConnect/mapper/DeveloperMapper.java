package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.common.DeveloperSummary;
import com.devconnect.DevConnect.dto.common.SkillSummary;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;

import java.util.List;

public final class DeveloperMapper {

    private DeveloperMapper() {}

    public static DeveloperResponse toResponse(Developer d) {
        return new DeveloperResponse(
                d.getDeveloperId(), d.getName(), d.getEmail(), d.getPhoneNumber(), d.getBio(),
                d.getGitHubURL(), d.getLinkedInURL(), d.getYearsOfExperience(),
                toSkillSummaries(d.getSkills()), d.getCreatedAt(), d.getUpdatedAt());
    }

    public static DeveloperSummary toSummary(Developer d) {
        return new DeveloperSummary(d.getDeveloperId(), d.getName(), d.getEmail());
    }

    public static List<SkillSummary> toSkillSummaries(List<Skill> skills) {
        if (skills == null) {
            return List.of();
        }
        return skills.stream()
                .map(s -> new SkillSummary(s.getId(), s.getName(), s.getCategory()))
                .toList();
    }
}
