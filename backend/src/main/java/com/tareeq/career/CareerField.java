package com.tareeq.career;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Represents a curated technology career field/track.
 */
@Entity
@Table(name = "career_fields")
public class CareerField {

    @Id
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String slug;

    @Column(name = "title_en", nullable = false, length = 150)
    private String titleEn;

    @Column(name = "title_ar", nullable = false, length = 150)
    private String titleAr;

    @Column(name = "tagline_en", nullable = false, length = 300)
    private String taglineEn;

    @Column(name = "tagline_ar", nullable = false, length = 300)
    private String taglineAr;

    @Column(name = "description_en", nullable = false, columnDefinition = "TEXT")
    private String descriptionEn;

    @Column(name = "description_ar", nullable = false, columnDefinition = "TEXT")
    private String descriptionAr;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(name = "math_intensity", nullable = false)
    private Integer mathIntensity;

    @Column(name = "coding_intensity", nullable = false)
    private Integer codingIntensity;

    @Column(name = "design_intensity", nullable = false)
    private Integer designIntensity;

    @Column(name = "beginner_friendliness", nullable = false)
    private Integer beginnerFriendliness;

    @Column(name = "global_demand_score", nullable = false)
    private Integer globalDemandScore;

    @Column(name = "remote_friendliness", nullable = false)
    private Integer remoteFriendliness;

    @Column(name = "avg_months_to_job_ready", nullable = false)
    private Integer avgMonthsToJobReady;

    @Column(name = "ideal_backgrounds", nullable = false, columnDefinition = "TEXT")
    private String idealBackgrounds;

    @Column(name = "core_skills", nullable = false, columnDefinition = "TEXT")
    private String coreSkills;

    @Column(name = "icon_name", nullable = false, length = 60)
    private String iconName;

    public Long getId() { return id; }
    public String getSlug() { return slug; }
    public String getTitleEn() { return titleEn; }
    public String getTitleAr() { return titleAr; }
    public String getTaglineEn() { return taglineEn; }
    public String getTaglineAr() { return taglineAr; }
    public String getDescriptionEn() { return descriptionEn; }
    public String getDescriptionAr() { return descriptionAr; }
    public String getCategory() { return category; }
    public Integer getMathIntensity() { return mathIntensity; }
    public Integer getCodingIntensity() { return codingIntensity; }
    public Integer getDesignIntensity() { return designIntensity; }
    public Integer getBeginnerFriendliness() { return beginnerFriendliness; }
    public Integer getGlobalDemandScore() { return globalDemandScore; }
    public Integer getRemoteFriendliness() { return remoteFriendliness; }
    public Integer getAvgMonthsToJobReady() { return avgMonthsToJobReady; }
    public String getIdealBackgrounds() { return idealBackgrounds; }
    public String getCoreSkills() { return coreSkills; }
    public String getIconName() { return iconName; }
}
