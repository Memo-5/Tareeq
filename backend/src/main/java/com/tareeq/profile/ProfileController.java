package com.tareeq.profile;

import com.tareeq.auth.User;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints for reading and updating the learner's background and circumstances profile.
 */
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ProfileDtos.ProfileResponse getMyProfile(@AuthenticationPrincipal User user) {
        return profileService.getProfile(user);
    }

    @PutMapping
    public ProfileDtos.ProfileResponse upsertMyProfile(@AuthenticationPrincipal User user,
                                                       @Valid @RequestBody ProfileDtos.UpsertProfileRequest request) {
        return profileService.upsertProfile(user, request);
    }
}
