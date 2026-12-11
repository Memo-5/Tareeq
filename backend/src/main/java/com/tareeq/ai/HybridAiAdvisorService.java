package com.tareeq.ai;

import com.tareeq.career.CareerField;
import com.tareeq.config.TareeqProperties;
import com.tareeq.profile.LearnerProfile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Hybrid advisor that always delivers smart deterministic guidance offline,
 * and optionally enriches responses via Gemini or OpenAI when configured.
 */
@Service
public class HybridAiAdvisorService implements AiAdvisorService {

    private static final Logger log = LoggerFactory.getLogger(HybridAiAdvisorService.class);

    private final TareeqProperties properties;
    private final RestClient restClient;

    public HybridAiAdvisorService(TareeqProperties properties, RestClient.Builder restClientBuilder) {
        this.properties = properties;
        this.restClient = restClientBuilder.build();
    }

    @Override
    public BilingualAdvice explainFieldRecommendation(LearnerProfile profile,
                                                      CareerField field,
                                                      int fitScore,
                                                      int estimatedMonths) {
        String deterministicEn = buildDeterministicFieldAdviceEn(profile, field, fitScore, estimatedMonths);
        String deterministicAr = buildDeterministicFieldAdviceAr(profile, field, fitScore, estimatedMonths);

        if (!isLlmEnabled()) {
            return new BilingualAdvice(deterministicEn, deterministicAr);
        }

        String prompt = """
                You are Tareeq, an encouraging technical career mentor.
                Learner: age %d, country %s, education %s (%s), experience %d years (%s), prior skills [%s],
                weekly hours %d, budget %s, goal %s.
                Recommended field: %s (fit score %d/100, estimated %d months).
                Write ONE concise 2-sentence personalized rationale in English, then '---', then ONE concise 2-sentence rationale in Arabic.
                """.formatted(
                profile.getAge(), profile.getCountryCode(), profile.getEducationLevel(),
                nullToDash(profile.getAcademicMajor()), profile.getYearsOfExperience(),
                nullToDash(profile.getCurrentRole()), nullToDash(profile.getPriorSkills()),
                profile.getWeeklyHoursAvailable(), profile.getBudgetLevel(), profile.getPrimaryGoal(),
                field.getTitleEn(), fitScore, estimatedMonths
        );

        return tryCallLlm(prompt)
                .map(HybridAiAdvisorService::splitEnAr)
                .orElse(new BilingualAdvice(deterministicEn, deterministicAr));
    }

    @Override
    public BilingualAdvice summarizePersonalizedRoadmap(LearnerProfile profile,
                                                        CareerField field,
                                                        int totalWeeks,
                                                        int fastTrackedCount) {
        String en = "Built a %d-week plan for %s tailored to your %d hrs/week schedule and %s budget. %s"
                .formatted(
                        totalWeeks,
                        field.getTitleEn(),
                        profile.getWeeklyHoursAvailable(),
                        profile.getBudgetLevel().toLowerCase(),
                        fastTrackedCount > 0
                                ? fastTrackedCount + " foundational step(s) were fast-tracked based on your existing skills."
                                : "Every step includes guided checklists and vetted resources so you never lose momentum."
                );

        String ar = "تم تصميم خطة مدتها %d أسبوعاً لمسار %s بما يناسب وقتك المتاح (%d ساعة أسبوعياً) وميزانيتك (%s). %s"
                .formatted(
                        totalWeeks,
                        field.getTitleAr(),
                        profile.getWeeklyHoursAvailable(),
                        translateBudgetAr(profile.getBudgetLevel()),
                        fastTrackedCount > 0
                                ? "تم تسريع " + fastTrackedCount + " خطوة تأسيسية بناءً على خبراتك السابقة."
                                : "كل خطوة مزوّدة بقائمة مهام ومصادر مختارة لمتابعتك خطوة بخطوة بدون تشتت."
                );

        return new BilingualAdvice(en, ar);
    }

    private String buildDeterministicFieldAdviceEn(LearnerProfile profile, CareerField field, int fitScore, int months) {
        StringBuilder sb = new StringBuilder();
        sb.append(field.getTitleEn())
                .append(" scores ")
                .append(fitScore)
                .append("% for your profile");
        if (profile.getWeeklyHoursAvailable() >= 15) {
            sb.append(", and with ")
                    .append(profile.getWeeklyHoursAvailable())
                    .append(" hrs/week you can reach job-readiness in ~")
                    .append(months)
                    .append(" months.");
        } else {
            sb.append(". With steady ")
                    .append(profile.getWeeklyHoursAvailable())
                    .append(" hrs/week consistency, expect ~")
                    .append(months)
                    .append(" months to build portfolio readiness.");
        }
        if ("FREELANCE".equalsIgnoreCase(profile.getPrimaryGoal()) && field.getRemoteFriendliness() >= 88) {
            sb.append(" Strong remote and freelance demand fits your goal.");
        } else if (profile.getAge() >= 30 && field.getBeginnerFriendliness() >= 6) {
            sb.append(" Practical deliverables outweigh age in hiring for this track.");
        }
        return sb.toString();
    }

    private String buildDeterministicFieldAdviceAr(LearnerProfile profile, CareerField field, int fitScore, int months) {
        StringBuilder sb = new StringBuilder();
        sb.append("يتوافق مسار ")
                .append(field.getTitleAr())
                .append(" بنسبة ")
                .append(fitScore)
                .append("% مع خلفيتك وظروفك؛ ومع تخصيص ")
                .append(profile.getWeeklyHoursAvailable())
                .append(" ساعة أسبوعياً يمكنك الوصول للجاهزية خلال نحو ")
                .append(months)
                .append(" أشهر.");
        if ("FREELANCE".equalsIgnoreCase(profile.getPrimaryGoal()) && field.getRemoteFriendliness() >= 88) {
            sb.append(" يتميز هذا المسار بفرص ممتازة للعمل الحر والعمل عن بُعد.");
        } else if (profile.getAge() >= 30 && field.getBeginnerFriendliness() >= 6) {
            sb.append(" يعتمد التوظيف في هذا المجال على جودة مشاريعك العملية وليس العمر.");
        }
        return sb.toString();
    }

    private boolean isLlmEnabled() {
        return properties.ai() != null
                && properties.ai().provider() != null
                && !"none".equalsIgnoreCase(properties.ai().provider())
                && properties.ai().apiKey() != null
                && !properties.ai().apiKey().isBlank();
    }

    @SuppressWarnings("unchecked")
    private Optional<String> tryCallLlm(String prompt) {
        try {
            String provider = properties.ai().provider().trim().toLowerCase();
            if ("openai".equals(provider)) {
                String model = (properties.ai().model() == null || properties.ai().model().isBlank())
                        ? "gpt-4o-mini" : properties.ai().model();
                Map<String, Object> body = Map.of(
                        "model", model,
                        "messages", List.of(Map.of("role", "user", "content", prompt)),
                        "temperature", 0.5
                );
                Map<String, Object> res = restClient.post()
                        .uri("https://api.openai.com/v1/chat/completions")
                        .header("Authorization", "Bearer " + properties.ai().apiKey())
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(body)
                        .retrieve()
                        .body(Map.class);
                if (res != null && res.get("choices") instanceof List<?> choices && !choices.isEmpty()) {
                    Object first = choices.get(0);
                    if (first instanceof Map<?, ?> choiceMap && choiceMap.get("message") instanceof Map<?, ?> msg) {
                        Object content = msg.get("content");
                        return Optional.ofNullable(content != null ? content.toString() : null);
                    }
                }
            } else if ("gemini".equals(provider)) {
                String model = (properties.ai().model() == null || properties.ai().model().isBlank())
                        ? "gemini-2.0-flash" : properties.ai().model();
                String url = "https://generativelanguage.googleapis.com/v1beta/models/"
                        + model + ":generateContent?key=" + properties.ai().apiKey();
                Map<String, Object> body = Map.of(
                        "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt))))
                );
                Map<String, Object> res = restClient.post()
                        .uri(url)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(body)
                        .retrieve()
                        .body(Map.class);
                if (res != null && res.get("candidates") instanceof List<?> candidates && !candidates.isEmpty()) {
                    Object first = candidates.get(0);
                    if (first instanceof Map<?, ?> cMap && cMap.get("content") instanceof Map<?, ?> contentMap
                            && contentMap.get("parts") instanceof List<?> parts && !parts.isEmpty()
                            && parts.get(0) instanceof Map<?, ?> pMap) {
                        Object text = pMap.get("text");
                        return Optional.ofNullable(text != null ? text.toString() : null);
                    }
                }
            }
        } catch (Exception ex) {
            log.warn("Optional LLM enrichment failed; using deterministic advice: {}", ex.getMessage());
        }
        return Optional.empty();
    }

    private static BilingualAdvice splitEnAr(String raw) {
        String[] parts = raw.split("---", 2);
        if (parts.length == 2) {
            return new BilingualAdvice(parts[0].trim(), parts[1].trim());
        }
        return new BilingualAdvice(raw.trim(), raw.trim());
    }

    private static String nullToDash(String v) {
        return (v == null || v.isBlank()) ? "-" : v;
    }

    private static String translateBudgetAr(String budget) {
        return switch (budget.toUpperCase()) {
            case "FREE" -> "مجانية بالكامل";
            case "LOW" -> "منخفضة";
            default -> "مرنة";
        };
    }
}
