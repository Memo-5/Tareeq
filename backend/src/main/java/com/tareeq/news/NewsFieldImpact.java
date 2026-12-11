package com.tareeq.news;

import com.tareeq.career.CareerField;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Links a news article to a specific career field with an impact rating and recommended action.
 */
@Entity
@Table(name = "news_field_impacts")
public class NewsFieldImpact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "article_id", nullable = false)
    private TechNewsArticle article;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "field_id", nullable = false)
    private CareerField field;

    @Column(name = "impact_type", nullable = false, length = 40)
    private String impactType;

    @Column(name = "impact_score", nullable = false)
    private Integer impactScore;

    @Column(name = "explanation_en", nullable = false, columnDefinition = "TEXT")
    private String explanationEn;

    @Column(name = "explanation_ar", nullable = false, columnDefinition = "TEXT")
    private String explanationAr;

    @Column(name = "recommended_action_en", nullable = false, length = 350)
    private String recommendedActionEn;

    @Column(name = "recommended_action_ar", nullable = false, length = 350)
    private String recommendedActionAr;

    public Long getId() { return id; }
    public TechNewsArticle getArticle() { return article; }
    public void setArticle(TechNewsArticle article) { this.article = article; }
    public CareerField getField() { return field; }
    public void setField(CareerField field) { this.field = field; }
    public String getImpactType() { return impactType; }
    public void setImpactType(String impactType) { this.impactType = impactType; }
    public Integer getImpactScore() { return impactScore; }
    public void setImpactScore(Integer impactScore) { this.impactScore = impactScore; }
    public String getExplanationEn() { return explanationEn; }
    public void setExplanationEn(String explanationEn) { this.explanationEn = explanationEn; }
    public String getExplanationAr() { return explanationAr; }
    public void setExplanationAr(String explanationAr) { this.explanationAr = explanationAr; }
    public String getRecommendedActionEn() { return recommendedActionEn; }
    public void setRecommendedActionEn(String recommendedActionEn) { this.recommendedActionEn = recommendedActionEn; }
    public String getRecommendedActionAr() { return recommendedActionAr; }
    public void setRecommendedActionAr(String recommendedActionAr) { this.recommendedActionAr = recommendedActionAr; }
}
