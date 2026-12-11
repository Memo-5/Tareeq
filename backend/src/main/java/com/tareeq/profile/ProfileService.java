package com.tareeq.profile;

import com.tareeq.auth.User;
import com.tareeq.common.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Manages learner profile persistence and normalization for downstream recommendation engines.
 */
@Service
public class ProfileService {

    private final LearnerProfileRepository profileRepository;

    public ProfileService(LearnerProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    @Transactional(readOnly = true)
    public ProfileDtos.ProfileResponse getProfile(User user) {
        LearnerProfile profile = requireProfile(user.getId());
        return ProfileDtos.ProfileResponse.from(profile);
    }

    @Transactional(readOnly = true)
    public LearnerProfile requireProfile(Long userId) {
        return profileRepository.findByUserId(userId)
                .orElseThrow(() -> ApiException.notFound("Learner profile not found. Complete onboarding first."));
    }

    @Transactional
    public ProfileDtos.ProfileResponse upsertProfile(User user, ProfileDtos.UpsertProfileRequest req) {
        LearnerProfile profile = profileRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    LearnerProfile created = new LearnerProfile();
                    created.setUser(user);
                    return created;
                });

        profile.setAge(req.age());
        profile.setCountryCode(req.countryCode().trim().toUpperCase());
        profile.setCity(trimOrNull(req.city()));
        profile.setEducationLevel(req.educationLevel().trim().toUpperCase());
        profile.setAcademicMajor(trimOrNull(req.academicMajor()));
        profile.setYearsOfExperience(req.yearsOfExperience());
        profile.setCurrentRole(trimOrNull(req.currentRole()));
        profile.setPriorSkills(joinNormalized(req.priorSkills()));
        profile.setWeeklyHoursAvailable(req.weeklyHoursAvailable());
        profile.setBudgetLevel(req.budgetLevel().trim().toUpperCase());
        profile.setPrimaryGoal(req.primaryGoal().trim().toUpperCase());
        profile.setPreferredResourceTypes(joinNormalized(req.preferredResourceTypes()));
        profile.setPreferredLanguage(req.preferredLanguage().trim().toLowerCase());
        profile.setRelocationWillingness(req.relocationWillingness().trim().toUpperCase());
        profile.setEnglishProficiency(req.englishProficiency().trim().toUpperCase());
        profile.setBioNotes(trimOrNull(req.bioNotes()));

        return ProfileDtos.ProfileResponse.from(profileRepository.save(profile));
    }

    private String joinNormalized(List<String> items) {
        if (items == null || items.isEmpty()) {
            return "";
        }
        return items.stream()
                .map(s -> s.trim().toLowerCase())
                .filter(s -> !s.isEmpty())
                .distinct()
                .collect(Collectors.joining(","));
    }

    private String trimOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
