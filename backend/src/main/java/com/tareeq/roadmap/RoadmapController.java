package com.tareeq.roadmap;

import com.tareeq.auth.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints for generating adaptive roadmaps, updating step progress, and logging daily check-ins.
 */
@RestController
@RequestMapping("/api/roadmaps")
public class RoadmapController {

    private final RoadmapService roadmapService;

    public RoadmapController(RoadmapService roadmapService) {
        this.roadmapService = roadmapService;
    }

    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    public RoadmapDtos.RoadmapView generate(@AuthenticationPrincipal User user,
                                            @Valid @RequestBody RoadmapDtos.GenerateRoadmapRequest request) {
        return roadmapService.generateRoadmap(user, request.fieldSlug());
    }

    @GetMapping("/active")
    public RoadmapDtos.RoadmapView getActive(@AuthenticationPrincipal User user) {
        return roadmapService.getActiveRoadmap(user);
    }

    @PatchMapping("/steps/{stepId}")
    public RoadmapDtos.RoadmapView updateStep(@AuthenticationPrincipal User user,
                                              @PathVariable Long stepId,
                                              @Valid @RequestBody RoadmapDtos.UpdateStepRequest request) {
        return roadmapService.updateStep(user, stepId, request);
    }

    @PostMapping("/{roadmapId}/check-ins")
    public RoadmapDtos.RoadmapView logCheckIn(@AuthenticationPrincipal User user,
                                              @PathVariable Long roadmapId,
                                              @Valid @RequestBody RoadmapDtos.DailyCheckInRequest request) {
        return roadmapService.logDailyCheckIn(user, roadmapId, request);
    }
}
