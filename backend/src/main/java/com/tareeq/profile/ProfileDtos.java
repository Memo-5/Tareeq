package com.tareeq.profile;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

public final class ProfileDtos {

    private ProfileDtos() {}

    public record UpsertProfileRequest(
            @NotNull @Min(13) @Max(85) Integer age,
            @NotBlank String countryCode,
            String city,
            @NotBlank String educationLevel,
            String academicMajor,
            @NotNull @Min(0) @Max(50) Integer yearsOfExperience,
            String currentRole,
            List<String> priorSkills,
            @NotNull @Min(2) @Max(80) Integer weeklyHoursAvailable,
            @NotBlank String budgetLevel,
            @NotBlank String primaryGoal,
            @NotEmpty List<String> preferredResourceTypes,
            @NotBlank String preferredLanguage,
            @NotBlank String relocationWillingness,
            @NotBlank String englishProficiency,
            String bioNotes
    ) {}

    public record ProfileResponse(
            Long id,
            Integer age,
            String countryCode,
            String city,
            String educationLevel,
            String academicMajor,
            Integer yearsOfExperience,
            String currentRole,
            List<String> priorSkills,
            Integer weeklyHoursAvailable,
            String budgetLevel,
            String primaryGoal,
            List<String> preferredResourceTypes,
            String preferredLanguage,
            String relocationWillingness,
            String englishProficiency,
            String bioNotes,
            Instant updatedAt
    ) {
        public static ProfileResponse from(LearnerProfile profile) {
            return new ProfileResponse(
                    profile.getId(),
                    profile.getAge(),
                    profile.getCountryCode(),
                    profile.getCity(),
                    profile.getEducationLevel(),
                    profile.getAcademicMajor(),
                    profile.getYearsOfExperience(),
                    profile.getCurrentRole(),
                    splitCsv(profile.getPriorSkills()),
                    profile.getWeeklyHoursAvailable(),
                    profile.getBudgetLevel(),
                    profile.getPrimaryGoal(),
                    splitCsv(profile.getPreferredResourceTypes()),
                    profile.getPreferredLanguage(),
                    profile.getRelocationWillingness(),
                    profile.getEnglishProficiency(),
                    profile.getBioNotes(),
                    profile.getUpdatedAt()
            );
        }

        private static List<String> splitCsv(String raw) {
            if (raw == null || raw.isBlank()) {
                return List.of();
            }
            return Arrays.stream(raw.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();
        }
    }
}
