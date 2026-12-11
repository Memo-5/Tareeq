package com.tareeq.career;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "curriculum_phases")
public class CurriculumPhase {

    @Id
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "field_id", nullable = false)
    private CareerField field;

    @Column(name = "phase_order", nullable = false)
    private Integer phaseOrder;

    @Column(name = "title_en", nullable = false, length = 180)
    private String titleEn;

    @Column(name = "title_ar", nullable = false, length = 180)
    private String titleAr;

    @Column(name = "description_en", nullable = false, columnDefinition = "TEXT")
    private String descriptionEn;

    @Column(name = "description_ar", nullable = false, columnDefinition = "TEXT")
    private String descriptionAr;

    @Column(name = "target_level", nullable = false, length = 40)
    private String targetLevel;

    public Long getId() { return id; }
    public CareerField getField() { return field; }
    public Integer getPhaseOrder() { return phaseOrder; }
    public String getTitleEn() { return titleEn; }
    public String getTitleAr() { return titleAr; }
    public String getDescriptionEn() { return descriptionEn; }
    public String getDescriptionAr() { return descriptionAr; }
    public String getTargetLevel() { return targetLevel; }
}
