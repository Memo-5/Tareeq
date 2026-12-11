package com.tareeq.news;

import com.tareeq.auth.User;
import com.tareeq.career.CareerField;
import com.tareeq.career.CareerFieldRepository;
import com.tareeq.config.TareeqProperties;
import com.tareeq.roadmap.RoadmapRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Serves tech news feeds, syncs live articles from Dev.to when online,
 * and computes personalized career-field impact analysis.
 */
@Service
public class NewsService {

    private static final Logger log = LoggerFactory.getLogger(NewsService.class);

    public record ImpactView(
            String fieldSlug,
            String fieldTitleEn,
            String fieldTitleAr,
            String impactType,
            Integer impactScore,
            String explanationEn,
            String explanationAr,
            String recommendedActionEn,
            String recommendedActionAr
    ) {}

    public record NewsArticleView(
            Long id,
            String titleEn,
            String titleAr,
            String summaryEn,
            String summaryAr,
            String sourceName,
            String sourceUrl,
            List<String> tags,
            Instant publishedAt,
            List<ImpactView> impacts,
            ImpactView primaryPersonalImpact
    ) {}

    private final TechNewsArticleRepository articleRepository;
    private final CareerFieldRepository fieldRepository;
    private final RoadmapRepository roadmapRepository;
    private final TareeqProperties properties;
    private final RestClient restClient;

    public NewsService(TechNewsArticleRepository articleRepository,
                       CareerFieldRepository fieldRepository,
                       RoadmapRepository roadmapRepository,
                       TareeqProperties properties,
                       RestClient.Builder restClientBuilder) {
        this.articleRepository = articleRepository;
        this.fieldRepository = fieldRepository;
        this.roadmapRepository = roadmapRepository;
        this.properties = properties;
        this.restClient = restClientBuilder.build();
    }

    @Transactional(readOnly = true)
    public List<NewsArticleView> listNews(String fieldSlugFilter) {
        return articleRepository.findAllByOrderByPublishedAtDesc().stream()
                .map(a -> toView(a, fieldSlugFilter))
                .filter(v -> fieldSlugFilter == null || fieldSlugFilter.isBlank()
                        || v.impacts().stream().anyMatch(i -> i.fieldSlug().equalsIgnoreCase(fieldSlugFilter)))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<NewsArticleView> getPersonalizedNews(User user, String explicitFieldSlug) {
        String targetSlug = explicitFieldSlug;
        if (targetSlug == null || targetSlug.isBlank()) {
            targetSlug = roadmapRepository.findFirstByUserIdAndActiveTrueOrderByCreatedAtDesc(user.getId())
                    .map(r -> r.getField().getSlug())
                    .orElse(null);
        }

        final String focusSlug = targetSlug;
        List<NewsArticleView> all = articleRepository.findAllByOrderByPublishedAtDesc().stream()
                .map(a -> toView(a, focusSlug))
                .toList();

        if (focusSlug == null) {
            return all;
        }

        // Put articles directly impacting the learner's active field first
        List<NewsArticleView> prioritized = new ArrayList<>();
        List<NewsArticleView> others = new ArrayList<>();
        for (NewsArticleView item : all) {
            if (item.primaryPersonalImpact() != null) {
                prioritized.add(item);
            } else {
                others.add(item);
            }
        }
        prioritized.addAll(others);
        return prioritized;
    }

    @Scheduled(cron = "${tareeq.news.sync-cron:0 0 */6 * * *}")
    @Transactional
    public void scheduledSync() {
        if (properties.news() != null && properties.news().syncEnabled()) {
            syncLatestFromDevTo();
        }
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public int syncLatestFromDevTo() {
        try {
            List<Map<String, Object>> articles = restClient.get()
                    .uri("https://dev.to/api/articles?top=3&per_page=6")
                    .retrieve()
                    .body(List.class);

            if (articles == null || articles.isEmpty()) {
                return 0;
            }

            List<CareerField> fields = fieldRepository.findAll();
            int inserted = 0;

            for (Map<String, Object> raw : articles) {
                String extId = "devto-" + raw.get("id");
                if (articleRepository.existsByExternalId(extId)) {
                    continue;
                }

                String title = str(raw.get("title"));
                String description = str(raw.get("description"));
                String url = str(raw.get("url"));
                String tags = raw.get("tag_list") instanceof List<?> tagList
                        ? String.join(",", tagList.stream().map(Object::toString).toList())
                        : str(raw.get("tags"));

                if (title.isBlank() || url.isBlank()) {
                    continue;
                }

                TechNewsArticle entity = new TechNewsArticle();
                entity.setExternalId(extId);
                entity.setTitleEn(truncate(title, 295));
                entity.setTitleAr("[خبر تقني] " + truncate(title, 280));
                entity.setSummaryEn(description.isBlank() ? title : description);
                entity.setSummaryAr(description.isBlank() ? title : description);
                entity.setSourceName("Dev.to");
                entity.setSourceUrl(url);
                entity.setTags(tags.toLowerCase(Locale.ROOT));
                entity.setPublishedAt(Instant.now());

                String searchable = (title + " " + description + " " + tags).toLowerCase(Locale.ROOT);
                for (CareerField field : fields) {
                    if (matchesField(searchable, field)) {
                        NewsFieldImpact impact = new NewsFieldImpact();
                        impact.setArticle(entity);
                        impact.setField(field);
                        impact.setImpactType("TREND_WATCH");
                        impact.setImpactScore(78);
                        impact.setExplanationEn("Relevant engineering update touching core skills in " + field.getTitleEn() + ".");
                        impact.setExplanationAr("تحديث تقني مرتبط بالمهارات الأساسية في مسار " + field.getTitleAr() + ".");
                        impact.setRecommendedActionEn("Read the article and connect one key takeaway to your current roadmap step.");
                        impact.setRecommendedActionAr("اقرأ المقال واربط فكرة عملية منه بخطوتك الحالية في الخريطة.");
                        entity.getImpacts().add(impact);
                    }
                }

                articleRepository.save(entity);
                inserted++;
            }
            return inserted;
        } catch (Exception ex) {
            log.info("Live news sync skipped (offline or upstream unavailable): {}", ex.getMessage());
            return 0;
        }
    }

    private boolean matchesField(String text, CareerField field) {
        return switch (field.getSlug()) {
            case "backend-java-spring" -> text.contains("java") || text.contains("spring") || text.contains("backend") || text.contains("api") || text.contains("sql");
            case "fullstack-web" -> text.contains("react") || text.contains("next") || text.contains("typescript") || text.contains("javascript") || text.contains("web");
            case "ai-ml-engineering" -> text.contains("ai") || text.contains("llm") || text.contains("machine learning") || text.contains("python") || text.contains("rag");
            case "data-engineering" -> text.contains("data") || text.contains("sql") || text.contains("postgres") || text.contains("analytics") || text.contains("spark");
            case "devops-cloud" -> text.contains("docker") || text.contains("kubernetes") || text.contains("cloud") || text.contains("devops") || text.contains("aws");
            case "cybersecurity" -> text.contains("security") || text.contains("owasp") || text.contains("auth") || text.contains("vulnerability");
            default -> false;
        };
    }

    private NewsArticleView toView(TechNewsArticle article, String personalFieldSlug) {
        List<ImpactView> impacts = article.getImpacts().stream()
                .map(i -> new ImpactView(
                        i.getField().getSlug(),
                        i.getField().getTitleEn(),
                        i.getField().getTitleAr(),
                        i.getImpactType(),
                        i.getImpactScore(),
                        i.getExplanationEn(),
                        i.getExplanationAr(),
                        i.getRecommendedActionEn(),
                        i.getRecommendedActionAr()
                ))
                .toList();

        ImpactView primary = null;
        if (personalFieldSlug != null && !personalFieldSlug.isBlank()) {
            primary = impacts.stream()
                    .filter(i -> i.fieldSlug().equalsIgnoreCase(personalFieldSlug))
                    .findFirst()
                    .orElse(null);
        }

        List<String> tagList = article.getTags() == null ? List.of() :
                Arrays.stream(article.getTags().split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .toList();

        return new NewsArticleView(
                article.getId(),
                article.getTitleEn(),
                article.getTitleAr(),
                article.getSummaryEn(),
                article.getSummaryAr(),
                article.getSourceName(),
                article.getSourceUrl(),
                tagList,
                article.getPublishedAt(),
                impacts,
                primary
        );
    }

    private static String str(Object o) {
        return o == null ? "" : o.toString().trim();
    }

    private static String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max);
    }
}
