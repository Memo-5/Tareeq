package com.tareeq.career;

import java.util.Arrays;
import java.util.List;

public final class CareerDtos {

    private CareerDtos() {}

    public record CareerFieldSummary(
            Long id,
            String slug,
            String titleEn,
            String titleAr,
            String taglineEn,
            String taglineAr,
            String descriptionEn,
            String descriptionAr,
            String category,
            Integer mathIntensity,
            Integer codingIntensity,
            Integer designIntensity,
            Integer beginnerFriendliness,
            Integer globalDemandScore,
            Integer remoteFriendliness,
            Integer avgMonthsToJobReady,
            List<String> coreSkills,
            String iconName
    ) {
        public static CareerFieldSummary from(CareerField f) {
            return new CareerFieldSummary(
                    f.getId(),
                    f.getSlug(),
                    f.getTitleEn(),
                    f.getTitleAr(),
                    f.getTaglineEn(),
                    f.getTaglineAr(),
                    f.getDescriptionEn(),
                    f.getDescriptionAr(),
                    f.getCategory(),
                    f.getMathIntensity(),
                    f.getCodingIntensity(),
                    f.getDesignIntensity(),
                    f.getBeginnerFriendliness(),
                    f.getGlobalDemandScore(),
                    f.getRemoteFriendliness(),
                    f.getAvgMonthsToJobReady(),
                    splitCsv(f.getCoreSkills()),
                    f.getIconName()
            );
        }
    }

    public record CareerFieldDetail(
            CareerFieldSummary field,
            List<PhasePreview> phases
    ) {}

    public record PhasePreview(
            Long id,
            Integer phaseOrder,
            String titleEn,
            String titleAr,
            String descriptionEn,
            String descriptionAr,
            String targetLevel,
            int stepCount,
            int totalEstimatedHours
    ) {}

    public record FieldRecommendation(
            CareerFieldSummary field,
            int fitScore,
            int estimatedMonthsForYou,
            List<String> matchedPriorSkills,
            String rationaleEn,
            String rationaleAr
    ) {}

    static List<String> splitCsv(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
