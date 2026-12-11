package com.tareeq.roadmap;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class RoadmapDtos {

    private RoadmapDtos() {}

    public record GenerateRoadmapRequest(@NotBlank String fieldSlug) {}

    public record UpdateStepRequest(
            @NotBlank String status,
            String userNotes
    ) {}

    public record DailyCheckInRequest(
            @NotNull @Min(5) @Max(720) Integer minutesStudied,
            @NotBlank String mood,
            String reflectionNote
    ) {}

    public record ResourceView(
            Long id,
            String titleEn,
            String titleAr,
            String resourceType,
            String provider,
            String url,
            String language,
            boolean isFree,
            Integer durationMinutes,
            String qualityNoteEn,
            String qualityNoteAr,
            boolean matchesPreference
    ) {}

    public record StepView(
            Long id,
            Integer stepOrder,
            String titleEn,
            String titleAr,
            String descriptionEn,
            String descriptionAr,
            List<String> checklistEn,
            List<String> checklistAr,
            Integer estimatedHours,
            String skillTag,
            String status,
            boolean fastTracked,
            String mentorTipEn,
            String mentorTipAr,
            String userNotes,
            Instant completedAt,
            List<ResourceView> resources
    ) {}

    public record PhaseView(
            Long id,
            Integer phaseOrder,
            String titleEn,
            String titleAr,
            String descriptionEn,
            String descriptionAr,
            Integer estimatedWeeks,
            int completedSteps,
            int totalSteps,
            List<StepView> steps
    ) {}

    public record CheckInView(
            Long id,
            LocalDate checkInDate,
            Integer minutesStudied,
            String mood,
            String reflectionNote
    ) {}

    public record NextBestAction(
            Long stepId,
            String phaseTitleEn,
            String phaseTitleAr,
            String stepTitleEn,
            String stepTitleAr,
            String guidanceEn,
            String guidanceAr,
            List<ResourceView> topResources
    ) {}

    public record RoadmapView(
            Long id,
            String fieldSlug,
            String fieldTitleEn,
            String fieldTitleAr,
            String titleEn,
            String titleAr,
            String mentorSummaryEn,
            String mentorSummaryAr,
            Integer weeklyHoursCommitted,
            Integer estimatedTotalWeeks,
            int completionPercentage,
            int completedSteps,
            int totalSteps,
            int remainingHours,
            int currentStreakDays,
            int totalMinutesStudied,
            NextBestAction nextBestAction,
            List<PhaseView> phases,
            List<CheckInView> recentCheckIns,
            Instant createdAt
    ) {}
}
