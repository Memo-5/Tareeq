package com.tareeq.opportunities;

import com.tareeq.auth.User;
import com.tareeq.profile.LearnerProfile;
import com.tareeq.profile.ProfileService;
import com.tareeq.roadmap.Roadmap;
import com.tareeq.roadmap.RoadmapRepository;
import com.tareeq.roadmap.RoadmapStep;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Matches global and regional job markets to a learner's age, degree, language, relocation willingness, and roadmap progress.
 */
@Service
public class OpportunityMatcherService {

    public record OpportunityView(
            Long id,
            String fieldSlug,
            String fieldTitleEn,
            String fieldTitleAr,
            String countryCode,
            String countryNameEn,
            String countryNameAr,
            String demandLevel,
            Integer demandScore,
            String entrySalaryUsdRange,
            String midSalaryUsdRange,
            String visaAccessibility,
            boolean requiresBachelors,
            boolean remoteFriendly,
            List<String> topHiringSkills,
            String marketSummaryEn,
            String marketSummaryAr,
            String pathwayTipEn,
            String pathwayTipAr,
            Integer personalFitScore,
            String readinessStatus,
            String personalNoteEn,
            String personalNoteAr
    ) {}

    private final CountryOpportunityRepository opportunityRepository;
    private final ProfileService profileService;
    private final RoadmapRepository roadmapRepository;

    public OpportunityMatcherService(CountryOpportunityRepository opportunityRepository,
                                     ProfileService profileService,
                                     RoadmapRepository roadmapRepository) {
        this.opportunityRepository = opportunityRepository;
        this.profileService = profileService;
        this.roadmapRepository = roadmapRepository;
    }

    @Transactional(readOnly = true)
    public List<OpportunityView> listAll(String fieldSlug) {
        List<CountryOpportunity> items = (fieldSlug != null && !fieldSlug.isBlank())
                ? opportunityRepository.findByFieldSlugOrderByDemandScoreDesc(fieldSlug.trim().toLowerCase(Locale.ROOT))
                : opportunityRepository.findAllByOrderByDemandScoreDesc();
        return items.stream().map(o -> toPublicView(o)).toList();
    }

    @Transactional(readOnly = true)
    public List<OpportunityView> matchForUser(User user, String explicitFieldSlug) {
        LearnerProfile profile = profileService.requireProfile(user.getId());
        Roadmap activeRoadmap = roadmapRepository.findFirstByUserIdAndActiveTrueOrderByCreatedAtDesc(user.getId()).orElse(null);

        String targetSlug = (explicitFieldSlug != null && !explicitFieldSlug.isBlank())
                ? explicitFieldSlug.trim().toLowerCase(Locale.ROOT)
                : (activeRoadmap != null ? activeRoadmap.getField().getSlug() : null);

        int roadmapCompletionPct = computeCompletionPct(activeRoadmap);

        List<CountryOpportunity> candidates = targetSlug != null
                ? opportunityRepository.findByFieldSlugOrderByDemandScoreDesc(targetSlug)
                : opportunityRepository.findAllByOrderByDemandScoreDesc();

        return candidates.stream()
                .map(opp -> scoreForLearner(opp, profile, roadmapCompletionPct))
                .sorted(Comparator.comparingInt(OpportunityView::personalFitScore).reversed())
                .toList();
    }

    private OpportunityView scoreForLearner(CountryOpportunity opp, LearnerProfile profile, int roadmapCompletionPct) {
        double score = opp.getDemandScore() * 0.6;
        List<String> notesEn = new ArrayList<>();
        List<String> notesAr = new ArrayList<>();

        boolean hasDegree = hasBachelorsOrHigher(profile.getEducationLevel());
        boolean isLocalCountry = opp.getCountryCode().equalsIgnoreCase(profile.getCountryCode());
        boolean isRemoteMarket = "REMOTE".equalsIgnoreCase(opp.getCountryCode());

        // Location & relocation fit
        if (isLocalCountry) {
            score += 20;
            notesEn.add("Local market — no visa barriers.");
            notesAr.add("سوقك المحلي — لا يتطلب تأشيرة عمل.");
        } else if (isRemoteMarket) {
            score += 18;
            notesEn.add("Global remote — accessible from " + profile.getCountryCode() + ".");
            notesAr.add("عمل عن بُعد متاح من بلدك (" + profile.getCountryCode() + ").");
        } else if ("LOCAL_ONLY".equalsIgnoreCase(profile.getRelocationWillingness())) {
            score -= 22;
            notesEn.add("Requires relocation (you marked local-only).");
            notesAr.add("يتطلب سفر وإقامة (بينما تفضّل العمل محلياً).");
        } else if ("REMOTE_ONLY".equalsIgnoreCase(profile.getRelocationWillingness())) {
            score += opp.isRemoteFriendly() ? 8 : -16;
        } else {
            score += 10;
        }

        // Degree vs visa requirements
        if (opp.isRequiresBachelors() && !hasDegree && !isLocalCountry && !isRemoteMarket) {
            score -= 14;
            notesEn.add("Visa typically expects a Bachelor's degree (or 3+ yrs experience).");
            notesAr.add("التأشيرة غالباً تشترط مؤهل جامعي أو خبرة موثقة +3 سنوات.");
        } else {
            score += 8;
        }

        // Age window (for points-based / visa caps)
        if (opp.getIdealMaxAge() != null && profile.getAge() > opp.getIdealMaxAge()) {
            score -= 10;
            notesEn.add("Age is above typical visa points sweet-spot (" + opp.getIdealMaxAge() + "); highlight senior expertise.");
            notesAr.add("العمر يتجاوز الفئة المثالية لنقاط التأشيرة (" + opp.getIdealMaxAge() + ")؛ ركّز على الخبرة العملية.");
        } else {
            score += 6;
        }

        // English proficiency check
        if (englishRank(profile.getEnglishProficiency()) >= englishRank(opp.getMinEnglishLevel())) {
            score += 8;
        } else {
            score -= 8;
            notesEn.add("Improve English toward " + opp.getMinEnglishLevel() + " for interviews.");
            notesAr.add("طوّر لغتك الإنجليزية نحو مستوى " + opp.getMinEnglishLevel() + " للمقابلات.");
        }

        // Experience & roadmap readiness boost
        score += Math.min(10, profile.getYearsOfExperience() * 2);
        score += roadmapCompletionPct * 0.12;

        int finalScore = (int) Math.max(30, Math.min(99, Math.round(score)));
        String readiness = (roadmapCompletionPct >= 75 && finalScore >= 75) ? "READY_TO_APPLY"
                : (roadmapCompletionPct >= 35 || profile.getYearsOfExperience() >= 2 ? "BUILDING_SKILLS" : "EARLY_STAGE");

        if (notesEn.isEmpty()) {
            notesEn.add("Strong alignment with your age, background, and goals.");
            notesAr.add("توافق قوي مع عمرك وخلفيتك وأهدافك المهنية.");
        }

        return new OpportunityView(
                opp.getId(),
                opp.getField().getSlug(),
                opp.getField().getTitleEn(),
                opp.getField().getTitleAr(),
                opp.getCountryCode(),
                opp.getCountryNameEn(),
                opp.getCountryNameAr(),
                opp.getDemandLevel(),
                opp.getDemandScore(),
                opp.getEntrySalaryUsdRange(),
                opp.getMidSalaryUsdRange(),
                opp.getVisaAccessibility(),
                opp.isRequiresBachelors(),
                opp.isRemoteFriendly(),
                splitCsv(opp.getTopHiringSkills()),
                opp.getMarketSummaryEn(),
                opp.getMarketSummaryAr(),
                opp.getPathwayTipEn(),
                opp.getPathwayTipAr(),
                finalScore,
                readiness,
                String.join(" ", notesEn),
                String.join(" ", notesAr)
        );
    }

    private OpportunityView toPublicView(CountryOpportunity opp) {
        return new OpportunityView(
                opp.getId(),
                opp.getField().getSlug(),
                opp.getField().getTitleEn(),
                opp.getField().getTitleAr(),
                opp.getCountryCode(),
                opp.getCountryNameEn(),
                opp.getCountryNameAr(),
                opp.getDemandLevel(),
                opp.getDemandScore(),
                opp.getEntrySalaryUsdRange(),
                opp.getMidSalaryUsdRange(),
                opp.getVisaAccessibility(),
                opp.isRequiresBachelors(),
                opp.isRemoteFriendly(),
                splitCsv(opp.getTopHiringSkills()),
                opp.getMarketSummaryEn(),
                opp.getMarketSummaryAr(),
                opp.getPathwayTipEn(),
                opp.getPathwayTipAr(),
                opp.getDemandScore(),
                "PUBLIC_PREVIEW",
                opp.getPathwayTipEn(),
                opp.getPathwayTipAr()
        );
    }

    private int computeCompletionPct(Roadmap roadmap) {
        if (roadmap == null) return 0;
        List<RoadmapStep> steps = roadmap.getPhases().stream()
                .flatMap(p -> p.getSteps().stream())
                .toList();
        if (steps.isEmpty()) return 0;
        long done = steps.stream()
                .filter(s -> "COMPLETED".equals(s.getStatus()) || "SKIPPED".equals(s.getStatus()))
                .count();
        return (int) Math.round((done * 100.0) / steps.size());
    }

    private boolean hasBachelorsOrHigher(String edu) {
        if (edu == null) return false;
        String u = edu.toUpperCase(Locale.ROOT);
        return u.contains("BACHELOR") || u.contains("MASTER") || u.contains("PHD");
    }

    private int englishRank(String level) {
        if (level == null) return 1;
        return switch (level.toUpperCase(Locale.ROOT)) {
            case "FLUENT", "NATIVE" -> 4;
            case "ADVANCED" -> 3;
            case "INTERMEDIATE" -> 2;
            default -> 1;
        };
    }

    private static List<String> splitCsv(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
