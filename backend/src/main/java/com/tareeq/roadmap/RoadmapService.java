package com.tareeq.roadmap;

import com.tareeq.ai.AiAdvisorService;
import com.tareeq.auth.User;
import com.tareeq.career.CareerField;
import com.tareeq.career.CareerFieldRepository;
import com.tareeq.career.CurriculumPhase;
import com.tareeq.career.CurriculumPhaseRepository;
import com.tareeq.career.CurriculumStep;
import com.tareeq.career.CurriculumStepRepository;
import com.tareeq.career.LearningResource;
import com.tareeq.career.LearningResourceRepository;
import com.tareeq.common.ApiException;
import com.tareeq.profile.LearnerProfile;
import com.tareeq.profile.ProfileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Generates adaptive personalized roadmaps and drives continuous step-by-step mentorship.
 */
@Service
public class RoadmapService {

    private static final Set<String> VALID_STATUSES = Set.of("NOT_STARTED", "IN_PROGRESS", "COMPLETED", "SKIPPED");
    private static final Set<String> VALID_MOODS = Set.of("ENERGIZED", "STEADY", "TIRED", "STUCK");

    private final RoadmapRepository roadmapRepository;
    private final RoadmapStepRepository roadmapStepRepository;
    private final DailyCheckInRepository checkInRepository;
    private final CareerFieldRepository fieldRepository;
    private final CurriculumPhaseRepository curriculumPhaseRepository;
    private final CurriculumStepRepository curriculumStepRepository;
    private final LearningResourceRepository resourceRepository;
    private final ProfileService profileService;
    private final AiAdvisorService aiAdvisorService;

    public RoadmapService(RoadmapRepository roadmapRepository,
                          RoadmapStepRepository roadmapStepRepository,
                          DailyCheckInRepository checkInRepository,
                          CareerFieldRepository fieldRepository,
                          CurriculumPhaseRepository curriculumPhaseRepository,
                          CurriculumStepRepository curriculumStepRepository,
                          LearningResourceRepository resourceRepository,
                          ProfileService profileService,
                          AiAdvisorService aiAdvisorService) {
        this.roadmapRepository = roadmapRepository;
        this.roadmapStepRepository = roadmapStepRepository;
        this.checkInRepository = checkInRepository;
        this.fieldRepository = fieldRepository;
        this.curriculumPhaseRepository = curriculumPhaseRepository;
        this.curriculumStepRepository = curriculumStepRepository;
        this.resourceRepository = resourceRepository;
        this.profileService = profileService;
        this.aiAdvisorService = aiAdvisorService;
    }

    @Transactional
    public RoadmapDtos.RoadmapView generateRoadmap(User user, String fieldSlug) {
        LearnerProfile profile = profileService.requireProfile(user.getId());
        CareerField field = fieldRepository.findBySlug(fieldSlug.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> ApiException.notFound("Career field not found: " + fieldSlug));

        // Deactivate any previous active roadmaps
        List<Roadmap> existing = roadmapRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        for (Roadmap prev : existing) {
            if (prev.isActive()) {
                prev.setActive(false);
                roadmapRepository.save(prev);
            }
        }

        Set<String> priorSkills = parseSkills(profile.getPriorSkills());
        int weeklyHours = Math.max(2, profile.getWeeklyHoursAvailable());

        Roadmap roadmap = new Roadmap();
        roadmap.setUser(user);
        roadmap.setField(field);
        roadmap.setTitleEn("Your " + field.getTitleEn() + " Roadmap");
        roadmap.setTitleAr("خريطتك المخصصة لمسار " + field.getTitleAr());
        roadmap.setWeeklyHoursCommitted(weeklyHours);
        roadmap.setActive(true);

        List<CurriculumPhase> templatePhases = curriculumPhaseRepository.findByFieldIdOrderByPhaseOrderAsc(field.getId());
        int totalWeeks = 0;
        int fastTrackedCount = 0;

        for (CurriculumPhase templatePhase : templatePhases) {
            RoadmapPhase phase = new RoadmapPhase();
            phase.setRoadmap(roadmap);
            phase.setPhaseOrder(templatePhase.getPhaseOrder());
            phase.setTitleEn(templatePhase.getTitleEn());
            phase.setTitleAr(templatePhase.getTitleAr());
            phase.setDescriptionEn(templatePhase.getDescriptionEn());
            phase.setDescriptionAr(templatePhase.getDescriptionAr());

            List<CurriculumStep> templateSteps = curriculumStepRepository.findByPhaseIdOrderByStepOrderAsc(templatePhase.getId());
            int phaseHours = 0;

            for (CurriculumStep tStep : templateSteps) {
                boolean knownSkill = tStep.isSkippableIfKnown()
                        && priorSkills.contains(tStep.getSkillTag().toLowerCase(Locale.ROOT));

                int adjustedHours = knownSkill ? Math.max(2, tStep.getEstimatedHours() / 4) : tStep.getEstimatedHours();
                phaseHours += adjustedHours;

                RoadmapStep step = new RoadmapStep();
                step.setRoadmapPhase(phase);
                step.setCurriculumStepId(tStep.getId());
                step.setStepOrder(tStep.getStepOrder());
                step.setTitleEn(tStep.getTitleEn());
                step.setTitleAr(tStep.getTitleAr());
                step.setDescriptionEn(tStep.getDescriptionEn());
                step.setDescriptionAr(tStep.getDescriptionAr());
                step.setActionChecklistEn(tStep.getActionChecklistEn());
                step.setActionChecklistAr(tStep.getActionChecklistAr());
                step.setEstimatedHours(adjustedHours);
                step.setSkillTag(tStep.getSkillTag());
                step.setFastTracked(knownSkill);
                step.setStatus(knownSkill ? "COMPLETED" : "NOT_STARTED");
                if (knownSkill) {
                    fastTrackedCount++;
                    step.setCompletedAt(Instant.now());
                    step.setMentorTipEn("Fast-tracked because you already have '" + tStep.getSkillTag() + "'. Review the checklist briefly if needed.");
                    step.setMentorTipAr("تم تسريع هذه الخطوة لوجود خبرة لديك في '" + tStep.getSkillTag() + "'. راجع المهام سريعاً وتقدم للأمام.");
                } else {
                    step.setMentorTipEn(buildStepTipEn(profile, tStep));
                    step.setMentorTipAr(buildStepTipAr(profile, tStep));
                }

                phase.getSteps().add(step);
            }

            int phaseWeeks = Math.max(1, (int) Math.ceil((double) phaseHours / weeklyHours));
            phase.setEstimatedWeeks(phaseWeeks);
            totalWeeks += phaseWeeks;
            roadmap.getPhases().add(phase);
        }

        roadmap.setEstimatedTotalWeeks(Math.max(2, totalWeeks));
        AiAdvisorService.BilingualAdvice summary = aiAdvisorService.summarizePersonalizedRoadmap(
                profile, field, roadmap.getEstimatedTotalWeeks(), fastTrackedCount);
        roadmap.setMentorSummaryEn(summary.en());
        roadmap.setMentorSummaryAr(summary.ar());

        Roadmap saved = roadmapRepository.save(roadmap);
        return toView(saved, profile);
    }

    @Transactional(readOnly = true)
    public RoadmapDtos.RoadmapView getActiveRoadmap(User user) {
        LearnerProfile profile = profileService.requireProfile(user.getId());
        Roadmap roadmap = roadmapRepository.findFirstByUserIdAndActiveTrueOrderByCreatedAtDesc(user.getId())
                .orElseThrow(() -> ApiException.notFound("No active roadmap yet. Choose a field to generate yours."));
        return toView(roadmap, profile);
    }

    @Transactional
    public RoadmapDtos.RoadmapView updateStep(User user, Long stepId, RoadmapDtos.UpdateStepRequest request) {
        String normalizedStatus = request.status().trim().toUpperCase(Locale.ROOT);
        if (!VALID_STATUSES.contains(normalizedStatus)) {
            throw ApiException.badRequest("Invalid step status. Allowed: " + VALID_STATUSES);
        }

        RoadmapStep step = roadmapStepRepository.findOwnedStep(stepId, user.getId())
                .orElseThrow(() -> ApiException.notFound("Roadmap step not found."));

        step.setStatus(normalizedStatus);
        if ("COMPLETED".equals(normalizedStatus)) {
            step.setCompletedAt(Instant.now());
        } else {
            step.setCompletedAt(null);
        }
        if (request.userNotes() != null) {
            step.setUserNotes(request.userNotes().trim());
        }
        roadmapStepRepository.save(step);

        LearnerProfile profile = profileService.requireProfile(user.getId());
        return toView(step.getRoadmapPhase().getRoadmap(), profile);
    }

    @Transactional
    public RoadmapDtos.RoadmapView logDailyCheckIn(User user, Long roadmapId, RoadmapDtos.DailyCheckInRequest request) {
        String mood = request.mood().trim().toUpperCase(Locale.ROOT);
        if (!VALID_MOODS.contains(mood)) {
            throw ApiException.badRequest("Invalid mood. Allowed: " + VALID_MOODS);
        }

        Roadmap roadmap = roadmapRepository.findById(roadmapId)
                .filter(r -> r.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> ApiException.notFound("Roadmap not found."));

        LocalDate today = LocalDate.now();
        DailyCheckIn checkIn = checkInRepository.findByUserIdAndRoadmapIdAndCheckInDate(user.getId(), roadmapId, today)
                .orElseGet(() -> {
                    DailyCheckIn created = new DailyCheckIn();
                    created.setUser(user);
                    created.setRoadmap(roadmap);
                    created.setCheckInDate(today);
                    return created;
                });

        checkIn.setMinutesStudied(request.minutesStudied());
        checkIn.setMood(mood);
        checkIn.setReflectionNote(request.reflectionNote() != null ? request.reflectionNote().trim() : null);
        checkInRepository.save(checkIn);

        LearnerProfile profile = profileService.requireProfile(user.getId());
        return toView(roadmap, profile);
    }

    private RoadmapDtos.RoadmapView toView(Roadmap roadmap, LearnerProfile profile) {
        List<Long> curriculumStepIds = roadmap.getPhases().stream()
                .flatMap(p -> p.getSteps().stream())
                .map(RoadmapStep::getCurriculumStepId)
                .filter(id -> id != null)
                .distinct()
                .toList();

        Map<Long, List<LearningResource>> resourcesByStepId = new HashMap<>();
        if (!curriculumStepIds.isEmpty()) {
            for (LearningResource res : resourceRepository.findByStepIdInOrderByIdAsc(curriculumStepIds)) {
                resourcesByStepId.computeIfAbsent(res.getStep().getId(), k -> new ArrayList<>()).add(res);
            }
        }

        Set<String> preferredFormats = parseSkills(profile.getPreferredResourceTypes());
        String preferredLang = profile.getPreferredLanguage() != null
                ? profile.getPreferredLanguage().toLowerCase(Locale.ROOT) : "ar";
        boolean freeOnlyPreferred = "FREE".equalsIgnoreCase(profile.getBudgetLevel());

        int totalSteps = 0;
        int completedSteps = 0;
        int remainingHours = 0;
        RoadmapStep nextCandidate = null;
        RoadmapPhase nextCandidatePhase = null;

        List<RoadmapDtos.PhaseView> phaseViews = new ArrayList<>();
        for (RoadmapPhase phase : roadmap.getPhases()) {
            int phaseCompleted = 0;
            List<RoadmapDtos.StepView> stepViews = new ArrayList<>();

            for (RoadmapStep step : phase.getSteps()) {
                totalSteps++;
                boolean isDone = "COMPLETED".equals(step.getStatus()) || "SKIPPED".equals(step.getStatus());
                if (isDone) {
                    completedSteps++;
                    phaseCompleted++;
                } else {
                    remainingHours += step.getEstimatedHours();
                    if (nextCandidate == null || "IN_PROGRESS".equals(step.getStatus())
                            && !"IN_PROGRESS".equals(nextCandidate.getStatus())) {
                        nextCandidate = step;
                        nextCandidatePhase = phase;
                    }
                }

                List<RoadmapDtos.ResourceView> rankedResources = rankResources(
                        resourcesByStepId.getOrDefault(step.getCurriculumStepId(), List.of()),
                        preferredFormats,
                        preferredLang,
                        freeOnlyPreferred
                );

                stepViews.add(new RoadmapDtos.StepView(
                        step.getId(),
                        step.getStepOrder(),
                        step.getTitleEn(),
                        step.getTitleAr(),
                        step.getDescriptionEn(),
                        step.getDescriptionAr(),
                        splitChecklist(step.getActionChecklistEn()),
                        splitChecklist(step.getActionChecklistAr()),
                        step.getEstimatedHours(),
                        step.getSkillTag(),
                        step.getStatus(),
                        step.isFastTracked(),
                        step.getMentorTipEn(),
                        step.getMentorTipAr(),
                        step.getUserNotes(),
                        step.getCompletedAt(),
                        rankedResources
                ));
            }

            phaseViews.add(new RoadmapDtos.PhaseView(
                    phase.getId(),
                    phase.getPhaseOrder(),
                    phase.getTitleEn(),
                    phase.getTitleAr(),
                    phase.getDescriptionEn(),
                    phase.getDescriptionAr(),
                    phase.getEstimatedWeeks(),
                    phaseCompleted,
                    phase.getSteps().size(),
                    stepViews
            ));
        }

        int completionPct = totalSteps == 0 ? 0 : (int) Math.round((completedSteps * 100.0) / totalSteps);

        List<DailyCheckIn> checkIns = checkInRepository.findByUserIdAndRoadmapIdOrderByCheckInDateDesc(
                roadmap.getUser().getId(), roadmap.getId());
        int totalMinutes = checkIns.stream().mapToInt(DailyCheckIn::getMinutesStudied).sum();
        int streak = calculateStreak(checkIns);

        RoadmapDtos.NextBestAction nextBestAction = buildNextBestAction(
                nextCandidate, nextCandidatePhase, resourcesByStepId, preferredFormats, preferredLang, freeOnlyPreferred);

        List<RoadmapDtos.CheckInView> recentCheckIns = checkIns.stream()
                .limit(14)
                .map(c -> new RoadmapDtos.CheckInView(
                        c.getId(), c.getCheckInDate(), c.getMinutesStudied(), c.getMood(), c.getReflectionNote()))
                .toList();

        return new RoadmapDtos.RoadmapView(
                roadmap.getId(),
                roadmap.getField().getSlug(),
                roadmap.getField().getTitleEn(),
                roadmap.getField().getTitleAr(),
                roadmap.getTitleEn(),
                roadmap.getTitleAr(),
                roadmap.getMentorSummaryEn(),
                roadmap.getMentorSummaryAr(),
                roadmap.getWeeklyHoursCommitted(),
                roadmap.getEstimatedTotalWeeks(),
                completionPct,
                completedSteps,
                totalSteps,
                remainingHours,
                streak,
                totalMinutes,
                nextBestAction,
                phaseViews,
                recentCheckIns,
                roadmap.getCreatedAt()
        );
    }

    private RoadmapDtos.NextBestAction buildNextBestAction(RoadmapStep step,
                                                           RoadmapPhase phase,
                                                           Map<Long, List<LearningResource>> resourcesByStepId,
                                                           Set<String> preferredFormats,
                                                           String preferredLang,
                                                           boolean freeOnlyPreferred) {
        if (step == null || phase == null) {
            return new RoadmapDtos.NextBestAction(
                    null,
                    "Completed!",
                    "اكتملت الخطة!",
                    "All roadmap steps are complete",
                    "أنهيت جميع خطوات الخريطة بنجاح",
                    "Keep checking Tech News and applying to matching Global Opportunities!",
                    "تابع أخبار التكنولوجيا باستمرار وابدأ التقديم على الفرص العالمية المناسبة لملفك!",
                    List.of()
            );
        }

        List<RoadmapDtos.ResourceView> topResources = rankResources(
                resourcesByStepId.getOrDefault(step.getCurriculumStepId(), List.of()),
                preferredFormats, preferredLang, freeOnlyPreferred
        ).stream().limit(3).toList();

        boolean inProgress = "IN_PROGRESS".equals(step.getStatus());
        String guidanceEn = inProgress
                ? "You're already moving on '" + step.getTitleEn() + "'. Complete the next checklist milestone and log today's check-in!"
                : "Start here today: dedicate 45–60 minutes to '" + step.getTitleEn() + "' using the top curated resource below.";
        String guidanceAr = inProgress
                ? "أنت تعمل حالياً على '" + step.getTitleAr() + "'. أنجز المهمة التالية من القائمة وسجّل متابعتك اليومية!"
                : "ابدأ من هنا اليوم: خصص 45-60 دقيقة لخطوة '" + step.getTitleAr() + "' عبر أفضل مصدر مختار لك بالأسفل.";

        return new RoadmapDtos.NextBestAction(
                step.getId(),
                phase.getTitleEn(),
                phase.getTitleAr(),
                step.getTitleEn(),
                step.getTitleAr(),
                guidanceEn,
                guidanceAr,
                topResources
        );
    }

    private List<RoadmapDtos.ResourceView> rankResources(List<LearningResource> raw,
                                                         Set<String> preferredFormats,
                                                         String preferredLang,
                                                         boolean freeOnlyPreferred) {
        return raw.stream()
                .map(r -> {
                    boolean matchesFormat = preferredFormats.isEmpty()
                            || preferredFormats.contains(r.getResourceType().toLowerCase(Locale.ROOT));
                    boolean matchesLang = r.getLanguage().equalsIgnoreCase(preferredLang);
                    boolean matchesBudget = !freeOnlyPreferred || r.isFree();
                    int score = (matchesBudget ? 10 : 0) + (matchesFormat ? 5 : 0) + (matchesLang ? 3 : 0);
                    return new ScoredResource(r, score, matchesFormat && matchesBudget);
                })
                .sorted(Comparator.comparingInt(ScoredResource::score).reversed())
                .map(sr -> {
                    LearningResource r = sr.res();
                    return new RoadmapDtos.ResourceView(
                            r.getId(), r.getTitleEn(), r.getTitleAr(), r.getResourceType(),
                            r.getProvider(), r.getUrl(), r.getLanguage(), r.isFree(),
                            r.getDurationMinutes(), r.getQualityNoteEn(), r.getQualityNoteAr(),
                            sr.matchesPref()
                    );
                })
                .toList();
    }

    private int calculateStreak(List<DailyCheckIn> descCheckIns) {
        if (descCheckIns.isEmpty()) {
            return 0;
        }
        Set<LocalDate> dates = descCheckIns.stream()
                .map(DailyCheckIn::getCheckInDate)
                .collect(Collectors.toSet());

        LocalDate cursor = LocalDate.now();
        if (!dates.contains(cursor)) {
            cursor = cursor.minusDays(1);
        }
        int streak = 0;
        while (dates.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }
        return streak;
    }

    private String buildStepTipEn(LearnerProfile profile, CurriculumStep step) {
        int sessionsNeeded = Math.max(1, (int) Math.ceil(step.getEstimatedHours() / 1.5));
        return "Break this into ~" + sessionsNeeded + " focused 90-minute sessions across your "
                + profile.getWeeklyHoursAvailable() + " hrs/week pace.";
    }

    private String buildStepTipAr(LearnerProfile profile, CurriculumStep step) {
        int sessionsNeeded = Math.max(1, (int) Math.ceil(step.getEstimatedHours() / 1.5));
        return "قسّم هذه الخطوة إلى نحو " + sessionsNeeded + " جلسات مركزة (90 دقيقة للجلسة) ضمن جدولك ("
                + profile.getWeeklyHoursAvailable() + " ساعة/أسبوع).";
    }

    private static List<String> splitChecklist(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        return Arrays.stream(raw.split("\\|"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private static Set<String> parseSkills(String csv) {
        Set<String> set = new HashSet<>();
        if (csv == null || csv.isBlank()) {
            return set;
        }
        Arrays.stream(csv.split(","))
                .map(s -> s.trim().toLowerCase(Locale.ROOT))
                .filter(s -> !s.isEmpty())
                .forEach(set::add);
        return set;
    }

    private record ScoredResource(LearningResource res, int score, boolean matchesPref) {}
}
