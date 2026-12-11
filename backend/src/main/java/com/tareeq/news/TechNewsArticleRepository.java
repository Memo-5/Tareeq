package com.tareeq.news;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TechNewsArticleRepository extends JpaRepository<TechNewsArticle, Long> {
    List<TechNewsArticle> findAllByOrderByPublishedAtDesc();
    boolean existsByExternalId(String externalId);
}
