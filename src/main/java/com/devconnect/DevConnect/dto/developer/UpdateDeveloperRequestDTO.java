package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * PUT body: full replacement of all client-editable fields.
 * Every field is applied as sent; omitted optional fields (githubUrl, linkedInUrl, skillIds) are cleared.
 */
public record UpdateDeveloperRequestDTO(
        String name,
        String email,
        String phoneNumber,
        String bio,
        String githubUrl,
        String linkedInUrl,
        Double yearsOfExperience,
        List<Long> skillIds) {
}
