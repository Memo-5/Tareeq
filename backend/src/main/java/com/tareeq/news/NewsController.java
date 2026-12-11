package com.tareeq.news;

import com.tareeq.auth.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Tech news feed and personalized career-field impact endpoints.
 */
@RestController
@RequestMapping("/api/news")
public class NewsController {

    private final NewsService newsService;

    public NewsController(NewsService newsService) {
        this.newsService = newsService;
    }

    @GetMapping
    public List<NewsService.NewsArticleView> listNews(@RequestParam(required = false) String fieldSlug) {
        return newsService.listNews(fieldSlug);
    }

    @GetMapping("/personalized")
    public List<NewsService.NewsArticleView> personalizedNews(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) String fieldSlug) {
        return newsService.getPersonalizedNews(user, fieldSlug);
    }

    @PostMapping("/sync")
    public Map<String, Integer> triggerSync() {
        int added = newsService.syncLatestFromDevTo();
        return Map.of("addedArticles", added);
    }
}
