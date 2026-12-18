package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * PATCH body: only non-null fields are applied.
 * Omitted fields and fields sent as explicit null are both left unchanged.
 */
public record PatchDeveloperRequestDTO(
        String name,
        String email,
        String phoneNumber,
        String bio,
        String githubUrl,
        String linkedInUrl,
        Double yearsOfExperience,
        List<Long> skillIds) {
}
