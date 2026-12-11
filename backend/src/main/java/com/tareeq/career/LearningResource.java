package com.tareeq.career;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "learning_resources")
public class LearningResource {

    @Id
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "step_id", nullable = false)
    private CurriculumStep step;

    @Column(name = "title_en", nullable = false, length = 220)
    private String titleEn;

    @Column(name = "title_ar", nullable = false, length = 220)
    private String titleAr;

    @Column(name = "resource_type", nullable = false, length = 30)
    private String resourceType;

    @Column(nullable = false, length = 100)
    private String provider;

    @Column(nullable = false, length = 500)
    private String url;

    @Column(nullable = false, length = 15)
    private String language;

    @Column(name = "is_free", nullable = false)
    private boolean isFree;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Column(name = "quality_note_en", length = 255)
    private String qualityNoteEn;

    @Column(name = "quality_note_ar", length = 255)
    private String qualityNoteAr;

    public Long getId() { return id; }
    public CurriculumStep getStep() { return step; }
    public String getTitleEn() { return titleEn; }
    public String getTitleAr() { return titleAr; }
    public String getResourceType() { return resourceType; }
    public String getProvider() { return provider; }
    public String getUrl() { return url; }
    public String getLanguage() { return language; }
    public boolean isFree() { return isFree; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public String getQualityNoteEn() { return qualityNoteEn; }
    public String getQualityNoteAr() { return qualityNoteAr; }
}
