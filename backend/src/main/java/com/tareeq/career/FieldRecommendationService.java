package com.tareeq.career;

import com.tareeq.ai.AiAdvisorService;
import com.tareeq.auth.User;
import com.tareeq.common.ApiException;
import com.tareeq.profile.LearnerProfile;
import com.tareeq.profile.ProfileService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Evaluates and ranks tech career fields against the learner's background, age, hours, budget, and goals.
 */
@Service
public class FieldRecommendationService {

    private final CareerFieldRepository fieldRepository;
    private final CurriculumPhaseRepository phaseRepository;
    private final CurriculumStepRepository stepRepository;
    private final ProfileService profileService;
    private final AiAdvisorService aiAdvisorService;

    public FieldRecommendationService(CareerFieldRepository fieldRepository,
                                      CurriculumPhaseRepository phaseRepository,
                                      CurriculumStepRepository stepRepository,
                                      ProfileService profileService,
                                      AiAdvisorService aiAdvisorService) {
        this.fieldRepository = fieldRepository;
        this.phaseRepository = phaseRepository;
        this.stepRepository = stepRepository;
        this.profileService = profileService;
        this.aiAdvisorService = aiAdvisorService;
    }

    @Transactional(readOnly = true)
    public List<CareerDtos.CareerFieldSummary> listAllFields() {
        return fieldRepository.findAll().stream()
                .sorted(Comparator.comparing(CareerField::getId))
                .map(CareerDtos.CareerFieldSummary::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CareerDtos.CareerFieldDetail getFieldBySlug(String slug) {
        CareerField field = fieldRepository.findBySlug(slug)
                .orElseThrow(() -> ApiException.notFound("Career field not found: " + slug));

        List<CareerDtos.PhasePreview> phases = phaseRepository.findByFieldIdOrderByPhaseOrderAsc(field.getId())
                .stream()
                .map(phase -> {
                    List<CurriculumStep> steps = stepRepository.findByPhaseIdOrderByStepOrderAsc(phase.getId());
                    int hours = steps.stream().mapToInt(CurriculumStep::getEstimatedHours).sum();
                    return new CareerDtos.PhasePreview(
                            phase.getId(),
                            phase.getPhaseOrder(),
                            phase.getTitleEn(),
                            phase.getTitleAr(),
                            phase.getDescriptionEn(),
                            phase.getDescriptionAr(),
                            phase.getTargetLevel(),
                            steps.size(),
                            hours
                    );
                })
                .toList();

        return new CareerDtos.CareerFieldDetail(CareerDtos.CareerFieldSummary.from(field), phases);
    }

    @Transactional(readOnly = true)
    public List<CareerDtos.FieldRecommendation> recommendForUser(User user) {
        LearnerProfile profile = profileService.requireProfile(user.getId());
        List<CareerField> fields = fieldRepository.findAll();
        Set<String> userSkills = parseNormalizedSet(profile.getPriorSkills());

        List<ScoredField> scored = new ArrayList<>();
        for (CareerField field : fields) {
            List<String> coreSkills = CareerDtos.splitCsv(field.getCoreSkills());
            List<String> matched = coreSkills.stream()
                    .filter(userSkills::contains)
                    .toList();

            int score = computeFitScore(profile, field, matched.size(), coreSkills.size());
            int estimatedMonths = estimateMonths(profile, field, matched.size(), coreSkills.size());
            scored.add(new ScoredField(field, score, estimatedMonths, matched));
        }

        scored.sort(Comparator.comparingInt(ScoredField::score).reversed());

        List<CareerDtos.FieldRecommendation> results = new ArrayList<>();
        for (int i = 0; i < scored.size(); i++) {
            ScoredField s = scored.get(i);
            // Enrich top 3 with optional LLM narrative; keep others instant deterministic
            AiAdvisorService.BilingualAdvice advice = i < 3
                    ? aiAdvisorService.explainFieldRecommendation(profile, s.field(), s.score(), s.months())
                    : new AiAdvisorService.BilingualAdvice(
                            s.field().getTaglineEn(),
                            s.field().getTaglineAr()
                    );
            results.add(new CareerDtos.FieldRecommendation(
                    CareerDtos.CareerFieldSummary.from(s.field()),
                    s.score(),
                    s.months(),
                    s.matched(),
                    advice.en(),
                    advice.ar()
            ));
        }
        return results;
    }

    private int computeFitScore(LearnerProfile profile, CareerField field, int matchedSkills, int totalCoreSkills) {
        double score = 46.0;

        // Global demand weight
        score += (field.getGlobalDemandScore() - 80) * 0.6;

        // Skill overlap bonus (up to +18)
        if (totalCoreSkills > 0) {
            score += ((double) matchedSkills / totalCoreSkills) * 18.0;
        }

        // Academic major / education alignment
        String edu = upper(profile.getEducationLevel());
        String major = upper(profile.getAcademicMajor());
        String ideal = upper(field.getIdealBackgrounds());

        if (major.contains("COMPUTER") || major.contains("SOFTWARE") || major.contains("CS") || major.contains("IT")) {
            if (ideal.contains("COMPUTER_SCIENCE")) score += 10;
        } else if (major.contains("MATH") || major.contains("STAT") || major.contains("PHYSICS")) {
            if (ideal.contains("MATHEMATICS") || field.getMathIntensity() >= 7) score += 12;
        } else if (major.contains("ENGINEER")) {
            if (ideal.contains("ENGINEERING")) score += 8;
        } else if (major.contains("BUSINESS") || major.contains("COMMERCE") || major.contains("FINANCE") || major.contains("ACCOUNT")) {
            if (ideal.contains("BUSINESS") || ideal.contains("FINANCE")) score += 9;
        } else if (major.contains("ART") || major.contains("DESIGN") || major.contains("MEDIA")) {
            if (field.getDesignIntensity() >= 6) score += 11;
        }

        if ("HIGH_SCHOOL".equals(edu) || "NONE".equals(edu) || "CAREER_SHIFT".equals(upper(profile.getPrimaryGoal()))) {
            score += (field.getBeginnerFriendliness() - 5) * 2.2;
        }

        // Primary goal alignment
        String goal = upper(profile.getPrimaryGoal());
        switch (goal) {
            case "FREELANCE" -> score += (field.getRemoteFriendliness() - 80) * 0.7;
            case "STARTUP" -> score += (field.getSlug().equals("fullstack-web") || field.getSlug().equals("ai-ml-engineering")) ? 8 : 2;
            case "ACADEMIC" -> score += (field.getMathIntensity() >= 6 ? 7 : 0);
            case "RELOCATION" -> score += (field.getGlobalDemandScore() >= 92 ? 7 : 3);
            default -> score += (field.getGlobalDemandScore() >= 90 ? 5 : 2);
        }

        // Time availability & age pragmatism
        if (profile.getWeeklyHoursAvailable() < 10) {
            score += (field.getBeginnerFriendliness() >= 7 ? 5 : -4);
        } else if (profile.getWeeklyHoursAvailable() >= 20) {
            score += 4;
        }

        if (profile.getAge() >= 32 && profile.getYearsOfExperience() >= 3) {
            // Experienced professionals switching careers often excel in Backend, Data, or DevOps
            if (field.getSlug().equals("backend-java-spring") || field.getSlug().equals("data-engineering")
                    || field.getSlug().equals("devops-cloud")) {
                score += 5;
            }
        }

        // Design preference signal
        String formats = upper(profile.getPreferredResourceTypes());
        if (formats.contains("PROJECT") && field.getCodingIntensity() >= 8) {
            score += 3;
        }

        return (int) Math.max(40, Math.min(98, Math.round(score)));
    }

    private int estimateMonths(LearnerProfile profile, CareerField field, int matchedSkills, int totalCoreSkills) {
        double baseMonths = field.getAvgMonthsToJobReady();
        double hoursFactor = 15.0 / Math.max(4, profile.getWeeklyHoursAvailable());
        double adjusted = baseMonths * Math.min(2.2, Math.max(0.65, hoursFactor));

        if (totalCoreSkills > 0 && matchedSkills > 0) {
            double skillDiscount = Math.min(0.35, ((double) matchedSkills / totalCoreSkills) * 0.45);
            adjusted *= (1.0 - skillDiscount);
        }
        return (int) Math.max(2, Math.round(adjusted));
    }

    private Set<String> parseNormalizedSet(String csv) {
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

    private static String upper(String s) {
        return s == null ? "" : s.trim().toUpperCase(Locale.ROOT);
    }

    private record ScoredField(CareerField field, int score, int months, List<String> matched) {}
}
